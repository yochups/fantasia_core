package arcane_andre.fantasia_core.mixin;

import arcane_andre.fantasia_core.config.StructureConfig;
import arcane_andre.fantasia_core.world.StructureStateData;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorStructureMixin {

    private static final TagKey<Structure> UNIQUE = TagKey.create(Registries.STRUCTURE,
            new ResourceLocation("fantasia_core", "unique"));

    @Inject(method = "tryGenerateStructure", at = @At("HEAD"), cancellable = true)
    private void fantasia$limitStructure(StructureSet.StructureSelectionEntry entry, StructureManager manager,
                                         RegistryAccess registryAccess, RandomState randomState,
                                         StructureTemplateManager templateManager, long seed, ChunkAccess chunk,
                                         ChunkPos chunkPos, SectionPos sectionPos,
                                         CallbackInfoReturnable<Boolean> cir) {
        if (!StructureConfig.ENABLED.get() || !entry.structure().is(UNIQUE)) {
            return;
        }
        ServerLevel level = fantasia$level(manager);
        if (level == null) {
            return;
        }
        ResourceLocation id = registryAccess.registryOrThrow(Registries.STRUCTURE).getKey(entry.structure().value());
        if (id == null || StructureStateData.get(level).getLocation(id).isPresent()) {
            cir.setReturnValue(false);
            return;
        }
        StructurePlacement placement = level.getChunkSource().getGeneratorState().possibleStructureSets().stream()
                .filter(set -> set.value().structures().stream().anyMatch(selected -> selected.structure().value() == entry.structure().value()))
                .map(set -> set.value().placement()).findFirst().orElse(null);
        if (!(placement instanceof RandomSpreadStructurePlacement spread)) {
            cir.setReturnValue(false);
            return;
        }
        int inner = StructureConfig.INNER_RADIUS.get();
        int outer = StructureConfig.OUTER_RADIUS.get();
        for (String ring : StructureConfig.RINGS.get()) {
            String[] parts = ring.split(":");
            if (parts.length == 3 && (parts[0] + ":" + parts[1]).equals(id.toString())) {
                String[] radii = parts[2].split("-");
                if (radii.length == 2) {
                    try {
                        inner = Integer.parseInt(radii[0]);
                        outer = Integer.parseInt(radii[1]);
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        if (!StructureStateData.get(level).plannedChunks(level, id, spread, inner, outer,
                StructureConfig.BORDER_MARGIN.get(), StructureConfig.CANDIDATE_COUNT.get()).contains(chunkPos)) {
            cir.setReturnValue(false);
        }
    }

    @Redirect(method = "tryGenerateStructure", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/structure/Structure;generate(Lnet/minecraft/core/RegistryAccess;Lnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/world/level/biome/BiomeSource;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplateManager;JLnet/minecraft/world/level/ChunkPos;ILnet/minecraft/world/level/LevelHeightAccessor;Ljava/util/function/Predicate;)Lnet/minecraft/world/level/levelgen/structure/StructureStart;"))
    private StructureStart fantasia$saveUniqueStart(Structure structure, RegistryAccess registry,
            ChunkGenerator generator, BiomeSource biomes, RandomState state,
            StructureTemplateManager templates, long seed, ChunkPos pos, int references,
            LevelHeightAccessor height, Predicate<Holder<Biome>> validBiome,
            StructureSet.StructureSelectionEntry entry, StructureManager manager,
            RegistryAccess registryAccess, RandomState randomState,
            StructureTemplateManager templateManager, long worldSeed, ChunkAccess chunk,
            ChunkPos chunkPos, SectionPos sectionPos) {
        if (!StructureConfig.ENABLED.get() || !entry.structure().is(UNIQUE)) {
            return structure.generate(registry, generator, biomes, state, templates, seed,
                    pos, references, height, validBiome);
        }
        ServerLevel level = fantasia$level(manager);
        ResourceLocation id = registry.registryOrThrow(Registries.STRUCTURE).getKey(structure);
        if (level == null || id == null) {
            return StructureStart.INVALID_START;
        }
        StructureStateData data = StructureStateData.get(level);
        synchronized (data) {
            if (data.getLocation(id).isPresent()) {
                return StructureStart.INVALID_START;
            }
            StructureStart start = structure.generate(registry, generator, biomes, state, templates,
                    seed, pos, references, height, validBiome);
            if (start.isValid()) {
                data.reserveAt(level, id, pos);
            }
            return start;
        }
    }

    private static ServerLevel fantasia$level(StructureManager manager) {
        LevelAccessor accessor = ((StructureManagerAccessor) manager).fantasia$getLevel();
        return accessor instanceof ServerLevel level ? level
                : accessor instanceof WorldGenRegion region ? region.getLevel() : null;
    }
}
