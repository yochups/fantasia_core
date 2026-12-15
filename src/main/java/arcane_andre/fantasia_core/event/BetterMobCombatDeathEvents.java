package arcane_andre.fantasia_core.event;

import arcane_andre.fantasia_core.FantasiaCore;
import me.Thelnfamous1.bettermobcombat.api.MobAttackWindup;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = FantasiaCore.MOD_ID)
public class BetterMobCombatDeathEvents {

    @SubscribeEvent
    public static void stopAttack(LivingDeathEvent event) {
        if (event.getEntity() instanceof Mob mob && mob instanceof MobAttackWindup windup) {
            windup.bettermobcombat$cancelUpswing();
        }
    }
}
