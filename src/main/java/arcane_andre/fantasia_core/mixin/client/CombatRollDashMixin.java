package arcane_andre.fantasia_core.mixin.client;

import arcane_andre.fantasia_core.config.ClientConfig;
import net.combatroll.client.Keybindings;
import net.combatroll.client.animation.AnimatablePlayer;
import net.combatroll.internals.RollManager;
import net.combatroll.internals.RollingEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Minecraft.class, priority = 500)
public class CombatRollDashMixin {

    private long fantasia$lastDash = Long.MIN_VALUE;

    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void fantasia$dashBeforeRoll(CallbackInfo ci) {
        Minecraft client = (Minecraft) (Object) this;
        LocalPlayer player = client.player;
        if (player == null || client.screen != null || client.isPaused()
                || ((KeyMappingAccessor) Keybindings.roll).fantasia$getClickCount() == 0) {
            return;
        }
        long now = System.nanoTime();
        long elapsed = now - fantasia$lastDash;
        if (fantasia$lastDash != Long.MIN_VALUE && elapsed >= 0
                && elapsed <= ClientConfig.DASH_DOUBLE_TAP_TICKS.get() * 50_000_000L) {
            fantasia$lastDash = Long.MIN_VALUE;
            return;
        }
        if (!Keybindings.roll.consumeClick()) {
            return;
        }
        if (fantasia$lastDash != Long.MIN_VALUE && elapsed >= 0
                && elapsed < ClientConfig.DASH_COOLDOWN_TICKS.get() * 50_000_000L) {
            return;
        }
        RollManager manager = ((RollingEntity) player).getRollManager();
        if (!manager.isEnabled || manager.isRolling() || !player.isAlive()
                || player.getAttributeValue(Attributes.MOVEMENT_SPEED) <= 0.0) {
            return;
        }
        float forward = player.input.forwardImpulse;
        float sideways = player.input.leftImpulse;
        Vec3 direction = forward == 0.0F && sideways == 0.0F
                ? new Vec3(0.0, 0.0, 1.0)
                : new Vec3(sideways, 0.0, forward).normalize();
        direction = direction.yRot((float) Math.toRadians(-player.getYRot()))
                .scale(ClientConfig.DASH_STRENGTH.get());
        player.push(direction.x, direction.y, direction.z);
        ((AnimatablePlayer) player).playRollAnimation("combatroll:dash", direction);
        fantasia$lastDash = now;
    }
}
