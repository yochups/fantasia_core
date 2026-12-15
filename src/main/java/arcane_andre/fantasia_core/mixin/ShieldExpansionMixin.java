package arcane_andre.fantasia_core.mixin;

import arcane_andre.fantasia_core.event.ShieldCombatEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.infernalstudios.shieldexp.access.LivingEntityAccess;
import org.infernalstudios.shieldexp.events.ShieldEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ShieldEvents.class, remap = false)
public class ShieldExpansionMixin {

    @Inject(method = "onLivingHurt", at = @At("HEAD"), cancellable = true)
    private static void fantasia$shieldDamage(LivingEntity entity, DamageSource source, float amount,
                                               CallbackInfoReturnable<Boolean> cir) {
        if (!(entity instanceof ServerPlayer player) || !ShieldCombatEvents.isShield(player.getUseItem())
                || !ShieldEvents.validateBlocking(player)
                || !(source.getMsgId().equals("player") || source.getMsgId().equals("mob"))) {
            return;
        }
        if (LivingEntityAccess.get(player).getParryWindow() > 0) {
            if (!ShieldCombatEvents.parry(player, amount,
                    source.getEntity() instanceof LivingEntity attacker ? attacker : null)) {
                player.stopUsingItem();
                cir.setReturnValue(false);
            }
        } else {
            cir.setReturnValue(false);
        }
    }
}
