package arcane_andre.fantasia_core.event;

import arcane_andre.fantasia_core.FantasiaCore;
import arcane_andre.fantasia_core.config.CombatConfig;
import arcane_andre.fantasia_core.network.CombatNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = FantasiaCore.MOD_ID)
public class ParryEvents {

    private static final String CAPACITY = "fantasia_core.parry_capacity";
    private static final String LAST_PARRY = "fantasia_core.last_parry";
    private static final String SPEED_UNTIL = "fantasia_core.parry_speed_until";
    private static final String RIPOSTE_TARGET = "fantasia_core.riposte_target";
    private static final String RIPOSTE_UNTIL = "fantasia_core.riposte_until";
    private static final UUID SPEED_MODIFIER = UUID.fromString("6e6d5914-793e-4b9c-a60b-59dfb6960f23");
    private static float clientCapacity = 1.0F;

    public static void setClientCapacity(float fraction) {
        clientCapacity = fraction;
    }

    public static float capacityFraction(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            return (float) (capacity(serverPlayer) / CombatConfig.PARRY_CAPACITY.get());
        }
        return clientCapacity;
    }

    public static boolean canParry(ServerPlayer player, float damage) {
        return !CombatConfig.PARRY_ENABLED.get() || damage <= capacity(player);
    }

    public static void breakParry(ServerPlayer player, float damage) {
        if (CombatConfig.PARRY_ENABLED.get()) {
            updateCapacity(player, 0.0);
            player.getPersistentData().putLong(LAST_PARRY, player.level().getGameTime());
            CombatNetwork.sendShake(player, Math.min(2.0F, 0.35F + damage * 0.04F), 8);
        }
    }

    public static void onParry(ServerPlayer player, LivingEntity attacker, float damage) {
        if (CombatConfig.PARRY_ENABLED.get()) {
            updateCapacity(player, capacity(player) - damage);
            player.getPersistentData().putLong(LAST_PARRY, player.level().getGameTime());
        }
        onShieldParry(player, attacker, damage);
    }

    public static void onShieldParry(ServerPlayer player, LivingEntity attacker, float damage) {
        AttributeInstance speed = player.getAttribute(Attributes.ATTACK_SPEED);
        if (speed != null) {
            speed.removeModifier(SPEED_MODIFIER);
            speed.addTransientModifier(new AttributeModifier(SPEED_MODIFIER, "Parry attack speed",
                    CombatConfig.PARRY_ATTACK_SPEED_BONUS.get(), AttributeModifier.Operation.MULTIPLY_TOTAL));
            player.getPersistentData().putLong(SPEED_UNTIL,
                    player.level().getGameTime() + CombatConfig.PARRY_ATTACK_SPEED_TICKS.get());
        }
        if (attacker != null) {
            StaggerEvents.countParry(attacker);
            if (CombatConfig.STAGGER_ENABLED.get() && CombatConfig.STAGGER_RIPOSTE_ENABLED.get()
                    && !(attacker instanceof Player)) {
                player.getPersistentData().putString(RIPOSTE_TARGET, attacker.getUUID().toString());
                player.getPersistentData().putLong(RIPOSTE_UNTIL,
                        player.level().getGameTime() + CombatConfig.STAGGER_RIPOSTE_WINDOW_TICKS.get());
            }
        }
        CombatNetwork.sendShake(player, Math.min(2.0F, 0.35F + damage * 0.04F), 8);
    }

    public static void onBlock(ServerPlayer player, float damage) {
        CombatNetwork.sendShake(player, Math.min(0.35F, 0.1F + damage * 0.01F), 5);
    }

    @SubscribeEvent
    public static void rechargeOnHit(LivingDamageEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof ServerPlayer player)
                || event.getEntity() == player || event.getAmount() <= 0.0F) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        LivingEntity target = event.getEntity();
        if (data.contains(RIPOSTE_TARGET)
                && data.getString(RIPOSTE_TARGET).equals(target.getUUID().toString())) {
            if (data.getLong(RIPOSTE_UNTIL) > player.level().getGameTime()) {
                StaggerEvents.staggerAfterParry(target);
            }
            data.remove(RIPOSTE_TARGET);
            data.remove(RIPOSTE_UNTIL);
        }
        removeSpeedBonus(player);
        if (!(event.getEntity() instanceof ServerPlayer) && CombatConfig.PARRY_ENABLED.get()
                && player.getPersistentData().contains(CAPACITY)) {
            updateCapacity(player, Math.min(CombatConfig.PARRY_CAPACITY.get(),
                    capacity(player) + CombatConfig.PARRY_RECHARGE_PER_HIT.get()));
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        if (data.contains(SPEED_UNTIL) && data.getLong(SPEED_UNTIL) <= player.level().getGameTime()) {
            removeSpeedBonus(player);
        }
        if (data.contains(RIPOSTE_UNTIL) && data.getLong(RIPOSTE_UNTIL) <= player.level().getGameTime()) {
            data.remove(RIPOSTE_TARGET);
            data.remove(RIPOSTE_UNTIL);
        }
        if (CombatConfig.PARRY_ENABLED.get() && data.contains(CAPACITY)
                && player.level().getGameTime() - data.getLong(LAST_PARRY) >= CombatConfig.PARRY_RECHARGE_DELAY_TICKS.get()) {
            data.remove(CAPACITY);
            CombatNetwork.sendParryCapacity(player, 1.0F);
        }
    }

    private static double capacity(ServerPlayer player) {
        return player.getPersistentData().contains(CAPACITY) ? player.getPersistentData().getDouble(CAPACITY)
                : CombatConfig.PARRY_CAPACITY.get();
    }

    private static void updateCapacity(ServerPlayer player, double value) {
        double maximum = CombatConfig.PARRY_CAPACITY.get();
        double remaining = Math.max(0.0, Math.min(maximum, value));
        player.getPersistentData().putDouble(CAPACITY, remaining);
        CombatNetwork.sendParryCapacity(player, (float) (remaining / maximum));
    }

    private static void removeSpeedBonus(ServerPlayer player) {
        AttributeInstance speed = player.getAttribute(Attributes.ATTACK_SPEED);
        if (speed != null) {
            speed.removeModifier(SPEED_MODIFIER);
        }
        player.getPersistentData().remove(SPEED_UNTIL);
    }
}
