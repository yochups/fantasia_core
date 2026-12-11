package arcane_andre.fantasia_core.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class StructureStateData extends SavedData {

    private final Map<ResourceLocation, Site> sites = new HashMap<>();

    public static StructureStateData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                StructureStateData::load, StructureStateData::new, "fantasia_core_structure_sites");
    }

    public boolean reserve(ServerLevel level, ResourceLocation id, BlockPos origin, int innerRadius, int outerRadius) {
        if (sites.containsKey(id) || innerRadius < 0 || outerRadius < innerRadius) {
            return false;
        }
        BlockPos spawn = level.getServer().overworld().getSharedSpawnPos();
        long dx = (long) origin.getX() - spawn.getX();
        long dz = (long) origin.getZ() - spawn.getZ();
        long distanceSquared = dx * dx + dz * dz;
        if (distanceSquared < (long) innerRadius * innerRadius
                || distanceSquared > (long) outerRadius * outerRadius) {
            return false;
        }
        sites.put(id, new Site(level.dimension().location(), origin));
        setDirty();
        return true;
    }

    public Optional<Location> getLocation(ResourceLocation id) {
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
