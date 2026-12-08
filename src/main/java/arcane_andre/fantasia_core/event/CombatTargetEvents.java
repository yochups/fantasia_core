package arcane_andre.fantasia_core.event;

import arcane_andre.fantasia_core.FantasiaCore;
import arcane_andre.fantasia_core.network.CombatNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = FantasiaCore.MOD_ID)
public class CombatTargetEvents {

    @SubscribeEvent
    public static void sendTargetState(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || player.tickCount % 5 != 0) {
            return;
        }

        boolean targeted = !player.serverLevel().getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(64), mob -> mob.isAlive() && mob.getTarget() == player).isEmpty();
        CombatNetwork.sendTargeted(player, targeted);
    }
}
