package arcane_andre.fantasia_core.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.LinkedHashSet;

public class StructureStateData extends SavedData {

    private static final int BORDER_MARGIN = 256;
    private final Map<ResourceLocation, Site> sites = new HashMap<>();

    public static StructureStateData get(ServerLevel level) {
        var storage = level.getServer().overworld().getDataStorage();
        synchronized (storage) {
            return storage.computeIfAbsent(StructureStateData::load, StructureStateData::new,
                    "fantasia_core_structure_sites");
        }
    }

    public synchronized boolean reserveAt(ServerLevel level, ResourceLocation id, ChunkPos chunk) {
        if (sites.containsKey(id)) {
            return false;
        }
        sites.put(id, new Site(level.dimension().location(), chunk.getMiddleBlockPosition(0)));
        setDirty();
        return true;
    }

    public synchronized Set<ChunkPos> plannedChunks(ServerLevel level, ResourceLocation id,
                                                        RandomSpreadStructurePlacement placement,
                                                        int innerRadius, int outerRadius, int borderMargin,
                                                        int candidates) {
        if (sites.containsKey(id) || innerRadius < 0 || outerRadius < innerRadius) {
            return Set.of();
        }
        BlockPos spawn = level.getServer().overworld().getSharedSpawnPos();
        WorldBorder border = level.getWorldBorder();
        RandomSource random = RandomSource.create(level.getSeed()
                ^ ((long) id.toString().hashCode() * 0x9E3779B97F4A7C15L));
        Set<ChunkPos> result = new LinkedHashSet<>();
        for (int attempt = 0; attempt < candidates * 16 && result.size() < candidates; ++attempt) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double radius = innerRadius + random.nextDouble() * (outerRadius - innerRadius);
            long x = spawn.getX() + Math.round(Math.cos(angle) * radius);
            long z = spawn.getZ() + Math.round(Math.sin(angle) * radius);
            if (x < Integer.MIN_VALUE || x > Integer.MAX_VALUE
                    || z < Integer.MIN_VALUE || z > Integer.MAX_VALUE) {
                continue;
            }
            ChunkPos chunk = placement.getPotentialStructureChunk(level.getSeed(), (int) x >> 4, (int) z >> 4);
            if (!placement.isStructureChunk(level.getChunkSource().getGeneratorState(), chunk.x, chunk.z)) {
                continue;
            }
            long dx = chunk.getMiddleBlockX() - (long) spawn.getX();
            long dz = chunk.getMiddleBlockZ() - (long) spawn.getZ();
            long distance = dx * dx + dz * dz;
            int margin = Math.max(BORDER_MARGIN, borderMargin);
            if (distance >= (long) innerRadius * innerRadius && distance <= (long) outerRadius * outerRadius
                    && chunk.getMinBlockX() - (double) margin >= border.getMinX()
                    && chunk.getMaxBlockX() + (double) margin <= border.getMaxX()
                    && chunk.getMinBlockZ() - (double) margin >= border.getMinZ()
                    && chunk.getMaxBlockZ() + (double) margin <= border.getMaxZ()) {
                result.add(chunk);
            }
        }
        return result;
    }

    public boolean reserve(ServerLevel level, ResourceLocation id, BlockPos origin, int innerRadius, int outerRadius) {
        return reserve(level, id, origin, innerRadius, outerRadius, BORDER_MARGIN);
    }

    public boolean reserve(ServerLevel level, ResourceLocation id, BlockPos origin, int innerRadius, int outerRadius,
                           int borderMargin) {
        if (sites.containsKey(id)) {
            return false;
        }
        Optional<Location> planned = ringPosition(level, id, innerRadius, outerRadius, borderMargin);
        if (planned.isEmpty() || origin.getX() != planned.get().origin().getX()
                || origin.getZ() != planned.get().origin().getZ()) {
            return false;
        }
        sites.put(id, new Site(level.dimension().location(), origin));
        setDirty();
        return true;
    }

    public Optional<Location> ringPosition(ServerLevel level, ResourceLocation id, int innerRadius, int outerRadius) {
        return ringPosition(level, id, innerRadius, outerRadius, BORDER_MARGIN);
    }

    public Optional<Location> ringPosition(ServerLevel level, ResourceLocation id, int innerRadius, int outerRadius,
                                           int borderMargin) {
        if (sites.containsKey(id)) {
            return getLocation(id);
        }
        if (innerRadius < 0 || outerRadius < innerRadius || borderMargin < 0) {
            return Optional.empty();
        }
        BlockPos spawn = level.getServer().overworld().getSharedSpawnPos();
        WorldBorder border = level.getWorldBorder();
        RandomSource random = RandomSource.create(level.getSeed()
                ^ ((long) id.toString().hashCode() * 0x9E3779B97F4A7C15L));
        int margin = Math.max(BORDER_MARGIN, borderMargin);
        for (int attempt = 0; attempt < 256; ++attempt) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double radius = innerRadius + random.nextDouble() * ((double) outerRadius - innerRadius);
            long x = spawn.getX() + Math.round(Math.cos(angle) * radius);
            long z = spawn.getZ() + Math.round(Math.sin(angle) * radius);
            if (x < Integer.MIN_VALUE || x > Integer.MAX_VALUE
                    || z < Integer.MIN_VALUE || z > Integer.MAX_VALUE) {
                continue;
            }
            long dx = x - spawn.getX();
            long dz = z - spawn.getZ();
            long distanceSquared = dx * dx + dz * dz;
            if (distanceSquared < (long) innerRadius * innerRadius
                    || distanceSquared > (long) outerRadius * outerRadius
                    || x - (double) margin < border.getMinX()
                    || x + (double) margin > border.getMaxX()
                    || z - (double) margin < border.getMinZ()
                    || z + (double) margin > border.getMaxZ()) {
                continue;
            }
            return Optional.of(new Location(level.dimension().location(), new BlockPos((int) x, spawn.getY(), (int) z)));
        }
        return Optional.empty();
    }

    public synchronized Optional<Location> getLocation(ResourceLocation id) {
        Site site = sites.get(id);
        return site == null ? Optional.empty() : Optional.of(new Location(site.dimension, site.origin));
    }

    public Optional<CompoundTag> getPieceState(ResourceLocation id, ResourceLocation piece) {
        Site site = sites.get(id);
        if (site == null || !site.pieces.containsKey(piece)) {
            return Optional.empty();
        }
        return Optional.of(site.pieces.get(piece).copy());
    }

    public boolean setPieceState(ResourceLocation id, ResourceLocation piece, CompoundTag state) {
        Site site = sites.get(id);
        if (site == null) {
            return false;
        }
        site.pieces.put(piece, state.copy());
        setDirty();
        return true;
    }

    private static StructureStateData load(CompoundTag tag) {
        StructureStateData data = new StructureStateData();
        ListTag entries = tag.getList("sites", Tag.TAG_COMPOUND);
        for (int i = 0; i < entries.size(); ++i) {
            CompoundTag entry = entries.getCompound(i);
            ResourceLocation id = ResourceLocation.tryParse(entry.getString("id"));
            ResourceLocation dimension = ResourceLocation.tryParse(entry.getString("dimension"));
            if (id == null || dimension == null) {
                continue;
            }
            Site site = new Site(dimension, BlockPos.of(entry.getLong("origin")));
            ListTag pieces = entry.getList("pieces", Tag.TAG_COMPOUND);
            for (int j = 0; j < pieces.size(); ++j) {
                CompoundTag part = pieces.getCompound(j);
                ResourceLocation pieceId = ResourceLocation.tryParse(part.getString("id"));
                if (pieceId != null) {
                    site.pieces.put(pieceId, part.getCompound("state").copy());
                }
            }
            data.sites.put(id, site);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag entries = new ListTag();
        for (Map.Entry<ResourceLocation, Site> item : sites.entrySet()) {
            CompoundTag entry = new CompoundTag();
            entry.putString("id", item.getKey().toString());
            entry.putString("dimension", item.getValue().dimension.toString());
            entry.putLong("origin", item.getValue().origin.asLong());
            ListTag pieces = new ListTag();
            for (Map.Entry<ResourceLocation, CompoundTag> part : item.getValue().pieces.entrySet()) {
                CompoundTag piece = new CompoundTag();
                piece.putString("id", part.getKey().toString());
                piece.put("state", part.getValue().copy());
                pieces.add(piece);
            }
            entry.put("pieces", pieces);
            entries.add(entry);
        }
        tag.put("sites", entries);
        return tag;
    }

    public record Location(ResourceLocation dimension, BlockPos origin) {
    }

    private static class Site {

        private final ResourceLocation dimension;
        private final BlockPos origin;
        private final Map<ResourceLocation, CompoundTag> pieces = new HashMap<>();

        private Site(ResourceLocation dimension, BlockPos origin) {
            this.dimension = dimension;
            this.origin = origin;
        }
    }
}
