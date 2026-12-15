package arcane_andre.fantasia_core.event;

import arcane_andre.fantasia_core.FantasiaCore;
import arcane_andre.fantasia_core.config.CombatConfig;
import arcane_andre.fantasia_core.sound.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = FantasiaCore.MOD_ID)
public class StaggerEvents {

    private static final String WINDOW_START = "fantasia_core.stagger_window_start";
    private static final String LAST_DAMAGE_TICK = "fantasia_core.stagger_last_damage_tick";
    private static final String LAST_PARRY_TICK = "fantasia_core.stagger_last_parry_tick";
    private static final String ACCUMULATED = "fantasia_core.stagger_damage";
    private static final String HITS = "fantasia_core.stagger_hits";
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
                || event.getEntity() instanceof Player || event.getEntity().isDeadOrDying()
                || !(event.getSource().getEntity() instanceof Player)
                || event.getAmount() <= 0.0F) {
            return;
        }
        LivingEntity target = event.getEntity();
        CompoundTag data = target.getPersistentData();
        long now = target.level().getGameTime();
        if (data.getLong(UNTIL) > now) {
            return;
        }
        resetWindow(data, now, LAST_DAMAGE_TICK);
        data.putFloat(ACCUMULATED, data.getFloat(ACCUMULATED) + event.getAmount());
        if (!data.contains(LAST_DAMAGE_TICK) || data.getLong(LAST_DAMAGE_TICK) != now) {
            data.putInt(HITS, data.getInt(HITS) + 1);
            data.putLong(LAST_DAMAGE_TICK, now);
        }
        if (data.getInt(HITS) >= CombatConfig.STAGGER_MIN_HITS.get()
                && data.getFloat(ACCUMULATED) >= target.getMaxHealth() * CombatConfig.STAGGER_DAMAGE_FRACTION.get()) {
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
        resetWindow(data, now, LAST_PARRY_TICK);
        if (data.contains(LAST_PARRY_TICK) && data.getLong(LAST_PARRY_TICK) == now) {
            return;
        }
        data.putLong(LAST_PARRY_TICK, now);
        int parries = data.getInt(PARRIES) + 1;
        data.putInt(PARRIES, parries);
        int required = CombatConfig.STAGGER_BASE_PARRIES.get()
                + (int) (target.getMaxHealth() / CombatConfig.STAGGER_HEALTH_PER_PARRY.get());
        if (parries >= required) {
            stagger(target, now);
        }
    }

    public static void staggerAfterParry(LivingEntity target) {
        if (!CombatConfig.STAGGER_ENABLED.get() || !CombatConfig.STAGGER_RIPOSTE_ENABLED.get()
                || target.level().isClientSide || target instanceof Player) {
            return;
        }
        long now = target.level().getGameTime();
        if (target.getPersistentData().getLong(UNTIL) <= now) {
            stagger(target, now);
        }
    }

    public static void forceStagger(LivingEntity target) {
        if (CombatConfig.STAGGER_ENABLED.get() && !target.level().isClientSide
                && !(target instanceof Player) && !target.isDeadOrDying()) {
            long now = target.level().getGameTime();
            if (target.getPersistentData().getLong(UNTIL) <= now) {
                stagger(target, now);
            }
        }
    }

    private static void resetWindow(CompoundTag data, long now, String lastHit) {
        if (!data.contains(WINDOW_START)
                || now < data.getLong(WINDOW_START)
                || now - data.getLong(WINDOW_START) >= CombatConfig.STAGGER_WINDOW_TICKS.get()
                || !data.contains(lastHit)
                || now < data.getLong(lastHit)
                || now - data.getLong(lastHit) > CombatConfig.STAGGER_MAX_GAP_TICKS.get()) {
            data.putFloat(ACCUMULATED, 0.0F);
            data.putInt(HITS, 0);
            data.putInt(PARRIES, 0);
            data.putLong(WINDOW_START, now);
            data.remove(LAST_DAMAGE_TICK);
            data.remove(LAST_PARRY_TICK);
        }
    }

    private static void stagger(LivingEntity target, long now) {
        CompoundTag data = target.getPersistentData();
        int duration = CombatConfig.STAGGER_DURATION_TICKS.get();
        data.putLong(UNTIL, now + duration);
        data.putFloat(ACCUMULATED, 0.0F);
        data.putInt(HITS, 0);
        data.putInt(PARRIES, 0);
        data.remove(WINDOW_START);
        data.remove(LAST_DAMAGE_TICK);
        data.remove(LAST_PARRY_TICK);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 1, false, false));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, 1, false, false));
        target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, duration, 1, false, false));
        ResourceLocation soundId = ResourceLocation.tryParse(CombatConfig.STAGGER_SOUND.get());
        SoundEvent sound = soundId == null ? null : ForgeRegistries.SOUND_EVENTS.getValue(soundId);
        target.level().playSound(null, target.blockPosition(), sound == null || sound == SoundEvents.SHIELD_BLOCK
                        ? ModSounds.STAGGER.get() : sound,
                SoundSource.HOSTILE, 1.0F, 0.85F);
    }
}
