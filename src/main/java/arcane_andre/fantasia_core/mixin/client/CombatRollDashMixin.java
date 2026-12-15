package arcane_andre.fantasia_core.mixin.client;

import arcane_andre.fantasia_core.config.ClientConfig;
import net.combatroll.client.Keybindings;
import net.combatroll.internals.RollingEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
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
        long now = player.level().getGameTime();
        if (fantasia$lastDash != Long.MIN_VALUE && now - fantasia$lastDash >= 0
                && now - fantasia$lastDash <= ClientConfig.DASH_DOUBLE_TAP_TICKS.get()) {
            fantasia$lastDash = Long.MIN_VALUE;
            return;
        }
        if (!Keybindings.roll.consumeClick()) {
            return;
        }
        if (fantasia$lastDash != Long.MIN_VALUE && now - fantasia$lastDash < ClientConfig.DASH_COOLDOWN_TICKS.get()) {
            return;
        }
        if (!((RollingEntity) player).getRollManager().isRollAvailable(player)) {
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
        fantasia$lastDash = now;
    }
}
