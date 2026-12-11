package arcane_andre.fantasia_core.event;

import arcane_andre.fantasia_core.FantasiaCore;
import arcane_andre.fantasia_core.config.CombatConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = FantasiaCore.MOD_ID)
public class StaggerEvents {

    private static final String WINDOW_START = "fantasia_core.stagger_window_start";
    private static final String ACCUMULATED = "fantasia_core.stagger_damage";
    private static final String PARRIES = "fantasia_core.stagger_parries";
    private static final String UNTIL = "fantasia_core.stagger_until";

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void increaseDamage(LivingHurtEvent event) {
        if (CombatConfig.STAGGER_ENABLED.get() && !(event.getEntity() instanceof Player)
                && event.getEntity().getPersistentData().getLong(UNTIL) > event.getEntity().level().getGameTime()) {
            event.setAmount((float) (event.getAmount() * CombatConfig.STAGGER_DAMAGE_MULTIPLIER.get()));
        }
    }

    @SubscribeEvent
    public static void countDamage(LivingDamageEvent event) {
        if (!CombatConfig.STAGGER_ENABLED.get() || event.getEntity().level().isClientSide
                || event.getEntity() instanceof Player || !(event.getSource().getEntity() instanceof Player)
                || event.getAmount() <= 0.0F) {
            return;
        }
        LivingEntity target = event.getEntity();
        CompoundTag data = target.getPersistentData();
        long now = target.level().getGameTime();
        if (data.getLong(UNTIL) > now) {
            return;
        }
        resetWindow(data, now);
        data.putFloat(ACCUMULATED, data.getFloat(ACCUMULATED) + event.getAmount());
        if (data.getFloat(ACCUMULATED) >= target.getMaxHealth() * CombatConfig.STAGGER_DAMAGE_FRACTION.get()) {
            stagger(target, now);
        }
    }

    public static void countParry(LivingEntity target) {
        if (!CombatConfig.STAGGER_ENABLED.get() || target.level().isClientSide || target instanceof Player) {
            return;
        }
        CompoundTag data = target.getPersistentData();
        long now = target.level().getGameTime();
        if (data.getLong(UNTIL) > now) {
            return;
        }
        resetWindow(data, now);
        int parries = data.getInt(PARRIES) + 1;
        data.putInt(PARRIES, parries);
        int required = CombatConfig.STAGGER_BASE_PARRIES.get()
                + (int) (target.getMaxHealth() / CombatConfig.STAGGER_HEALTH_PER_PARRY.get());
        if (parries >= required) {
            stagger(target, now);
        }
    }

    private static void resetWindow(CompoundTag data, long now) {
        if (!data.contains(WINDOW_START)
                || now - data.getLong(WINDOW_START) >= CombatConfig.STAGGER_WINDOW_TICKS.get()) {
            data.putFloat(ACCUMULATED, 0.0F);
            data.putInt(PARRIES, 0);
            data.putLong(WINDOW_START, now);
        }
    }

    private static void stagger(LivingEntity target, long now) {
        CompoundTag data = target.getPersistentData();
        int duration = CombatConfig.STAGGER_DURATION_TICKS.get();
        data.putLong(UNTIL, now + duration);
        data.putFloat(ACCUMULATED, 0.0F);
        data.putInt(PARRIES, 0);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 1));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, 1));
        target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, duration, 1));
    }
}
