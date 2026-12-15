package arcane_andre.fantasia_core.event;

import arcane_andre.fantasia_core.FantasiaCore;
import net.joefoxe.hexerei.client.renderer.entity.custom.OwlEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.world.ForgeChunkManager;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = FantasiaCore.MOD_ID)
public class OwlDeliveryChunkEvents {

    private static final String DIMENSION = "fantasia_core.owl_chunk_dimension";
    private static final String X = "fantasia_core.owl_chunk_x";
    private static final String Z = "fantasia_core.owl_chunk_z";

    @SubscribeEvent
    public static void update(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof OwlEntity owl) || !(owl.level() instanceof ServerLevel level)) {
            return;
        }
        CompoundTag data = owl.getPersistentData();
        if (!owl.messagingController.isDelivering()) {
            release(owl, level, data);
            return;
        }
        ChunkPos current = owl.chunkPosition();
        String dimension = level.dimension().location().toString();
        if (data.contains(DIMENSION) && data.getString(DIMENSION).equals(dimension)
                && data.getInt(X) == current.x && data.getInt(Z) == current.z) {
            return;
        }
        for (int x = current.x - 1; x <= current.x + 1; ++x) {
            for (int z = current.z - 1; z <= current.z + 1; ++z) {
                ForgeChunkManager.forceChunk(level, FantasiaCore.MOD_ID, owl, x, z, true, true);
            }
        }
        release(owl, level, data);
        data.putString(DIMENSION, dimension);
        data.putInt(X, current.x);
        data.putInt(Z, current.z);
    }

    @SubscribeEvent
    public static void releaseOnDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof OwlEntity owl && owl.level() instanceof ServerLevel level) {
            release(owl, level, owl.getPersistentData());
        }
    }

    private static void release(OwlEntity owl, ServerLevel current, CompoundTag data) {
        if (!data.contains(DIMENSION)) {
            return;
        }
        ResourceLocation location = ResourceLocation.tryParse(data.getString(DIMENSION));
        ServerLevel level = location == null ? null : current.getServer().getLevel(
                ResourceKey.create(Registries.DIMENSION, location));
        if (level != null) {
            int centerX = data.getInt(X);
            int centerZ = data.getInt(Z);
            for (int x = centerX - 1; x <= centerX + 1; ++x) {
                for (int z = centerZ - 1; z <= centerZ + 1; ++z) {
                    ForgeChunkManager.forceChunk(level, FantasiaCore.MOD_ID, owl, x, z, false, true);
                }
            }
        }
        data.remove(DIMENSION);
        data.remove(X);
        data.remove(Z);
    }
}
