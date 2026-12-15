package arcane_andre.fantasia_core.mixin;

import arcane_andre.fantasia_core.config.CombatConfig;
import arcane_andre.fantasia_core.event.ParryEvents;
import fuzs.puzzleslib.api.event.v1.core.EventResult;
import fuzs.puzzleslib.api.event.v1.data.MutableFloat;
import fuzs.swordblockingmechanics.handler.SwordBlockingHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SwordBlockingHandler.class, remap = false)
public abstract class SwordBlockingHandlerMixin {

    @Shadow private static boolean canBlockDamageSource(Player player, DamageSource source) {
        throw new AssertionError();
    }

    @Inject(method = "onLivingAttack", at = @At("HEAD"))
    private static void fantasia$limitParry(LivingEntity entity, DamageSource source, float damage,
                                              CallbackInfoReturnable<EventResult> cir) {
        if (entity instanceof ServerPlayer player && CombatConfig.PARRY_ENABLED.get()
                && SwordBlockingHandler.isActiveItemStackBlocking(player)
                && SwordBlockingHandler.getParryStrengthScale(player) > 0.0
                && canBlockDamageSource(player, source) && !ParryEvents.canParry(player, damage)) {
            ParryEvents.breakParry(player, damage);
            player.stopUsingItem();
        }
    }

    @Inject(method = "onLivingAttack", at = @At("RETURN"))
    private static void fantasia$onParry(LivingEntity entity, DamageSource source, float damage,
                                          CallbackInfoReturnable<EventResult> cir) {
        if (entity instanceof ServerPlayer player && cir.getReturnValue() == EventResult.INTERRUPT
                && SwordBlockingHandler.getParryStrengthScale(player) > 0.0) {
            ParryEvents.onParry(player, source.getEntity() instanceof LivingEntity attacker ? attacker : null, damage);
        }
    }

    @Inject(method = "onLivingHurt", at = @At("RETURN"))
    private static void fantasia$onBlock(LivingEntity entity, DamageSource source, MutableFloat amount,
                                          CallbackInfoReturnable<EventResult> cir) {
        if (entity instanceof ServerPlayer player && SwordBlockingHandler.isActiveItemStackBlocking(player)
                && canBlockDamageSource(player, source) && amount.getAsFloat() > 0.0F) {
            ParryEvents.onBlock(player, amount.getAsFloat());
        }
    }

    @Inject(method = "getParryStrengthScale", at = @At("RETURN"), cancellable = true)
    private static void fantasia$shortenParryWindow(Player player, CallbackInfoReturnable<Double> cir) {
        if (CombatConfig.PARRY_ENABLED.get() && cir.getReturnValue() > 0.0) {
            double spent = 1.0 - ParryEvents.capacityFraction(player);
            cir.setReturnValue(Math.max(0.0, cir.getReturnValue() - spent * CombatConfig.PARRY_TIMING_PENALTY.get()));
        }
    }
}
