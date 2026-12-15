package arcane_andre.fantasia_core.mixin.client;

import arcane_andre.fantasia_core.config.CombatConfig;
import arcane_andre.fantasia_core.client.CombatRollInput;
import net.combatroll.CombatRoll;
import net.combatroll.api.EntityAttributes_CombatRoll;
import net.combatroll.client.Keybindings;
import net.combatroll.client.RollEffect;
import net.combatroll.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.combatroll.internals.RollManager;
import net.combatroll.internals.RollingEntity;
import net.combatroll.network.Packets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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
        if (!CombatRollInput.isDown()) {
            CombatRollInput.setReleased(true);
        }
        RollManager manager = ((RollingEntity) player).getRollManager();
        if (Keybindings.roll.consumeClick()) {
            long now = System.nanoTime();
            long elapsed = now - fantasia$lastDash;
            if (fantasia$lastDash != Long.MIN_VALUE && CombatRollInput.wasReleased()
                    && elapsed >= CombatConfig.DASH_MIN_TAP_TICKS.get() * 50_000_000L
                    && elapsed <= CombatConfig.DASH_DOUBLE_TAP_TICKS.get() * 50_000_000L) {
                ((RollManagerAccessor) manager).fantasia$setTimeSinceLastRoll(RollManager.rollDuration() + 1);
                if ((CombatRoll.config.allow_rolling_while_airborn || player.onGround())
                        && manager.isRollAvailable(player)) {
                    fantasia$roll(player, manager);
                    fantasia$lastDash = Long.MIN_VALUE;
                    CombatRollInput.setReleased(false);
                }
            } else if ((fantasia$lastDash == Long.MIN_VALUE || elapsed < 0
                    || elapsed >= CombatConfig.DASH_COOLDOWN_TICKS.get() * 50_000_000L)
                    && player.onGround()
                    && manager.isRollAvailable(player)) {
                Vec3 direction = fantasia$direction(player).scale(CombatConfig.DASH_STRENGTH.get());
                player.push(direction.x, direction.y, direction.z);
                manager.onRoll(player);
                RollEffect.Visuals visuals = new RollEffect.Visuals("combatroll:dash", RollEffect.Particles.PUFF);
                ClientPlayNetworking.send(Packets.RollPublish.ID,
                        new Packets.RollPublish(player.getId(), visuals, direction).write());
                RollEffect.playVisuals(visuals, player, direction);
                fantasia$lastDash = now;
                CombatRollInput.setReleased(!CombatRollInput.isDown());
            }
        }
        while (Keybindings.roll.consumeClick()) {
        }
    }

    private static void fantasia$roll(LocalPlayer player, RollManager manager) {
        Vec3 direction = fantasia$direction(player).scale(CombatConfig.ROLL_STRENGTH.get() *
                Math.max(1.0, EntityAttributes_CombatRoll.getAttributeValue(player,
                        EntityAttributes_CombatRoll.Type.DISTANCE) + CombatRoll.config.additional_roll_distance));
        if (player.isInWater()) {
            direction = direction.scale(Math.min(player.getFluidHeight(FluidTags.WATER), 1.0) * 0.5);
        }
        if (player.isInLava()) {
            direction = direction.scale(0.3);
        }
        Block block = player.level().getBlockState(player.blockPosition().below()).getBlock();
        float friction = block.getFriction();
        float defaultFriction = Blocks.GRASS_BLOCK.getFriction();
        if (friction > defaultFriction) {
            double multiplier = defaultFriction / friction;
            direction = direction.scale(multiplier * multiplier);
        }
        player.setDeltaMovement(0.0, player.getDeltaMovement().y, 0.0);
        player.push(direction.x, direction.y, direction.z);
        manager.onRoll(player);
        RollEffect.Visuals visuals = new RollEffect.Visuals("combatroll:roll", RollEffect.Particles.PUFF);
        ClientPlayNetworking.send(Packets.RollPublish.ID,
                new Packets.RollPublish(player.getId(), visuals, direction).write());
        RollEffect.playVisuals(visuals, player, direction);
    }

    private static Vec3 fantasia$direction(LocalPlayer player) {
        float forward = player.input.forwardImpulse;
        float sideways = player.input.leftImpulse;
        Vec3 direction = forward == 0.0F && sideways == 0.0F
                ? new Vec3(0.0, 0.0, 1.0)
                : new Vec3(sideways, 0.0, forward).normalize();
        return direction.yRot((float) Math.toRadians(-player.getYRot()));
    }
}
