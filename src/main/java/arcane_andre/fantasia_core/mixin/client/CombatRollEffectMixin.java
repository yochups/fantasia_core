package arcane_andre.fantasia_core.mixin.client;

import arcane_andre.fantasia_core.sound.ModSounds;
import net.combatroll.client.CombatRollClient;
import net.combatroll.client.RollEffect;
import net.combatroll.client.animation.AnimatablePlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RollEffect.class, remap = false)
public class CombatRollEffectMixin {

    @Inject(method = "playVisuals", at = @At("HEAD"), cancellable = true, remap = false)
    private static void fantasia$playWithoutParticles(RollEffect.Visuals visuals, Player player, Vec3 direction,
                                                       CallbackInfo ci) {
        ((AnimatablePlayer) player).playRollAnimation(visuals.animationName(), direction);
        if (CombatRollClient.config.playRollSound) {
            SoundEvent sound = visuals.animationName().equals("combatroll:dash")
                    ? ModSounds.DASH.get() : ModSounds.ROLL.get();
            player.level().playLocalSound(player.getX(), player.getY(), player.getZ(), sound,
                    SoundSource.PLAYERS, 1.0F, 1.0F, true);
        }
        ci.cancel();
    }
}
