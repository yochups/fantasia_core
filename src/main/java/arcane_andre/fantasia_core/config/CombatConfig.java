package arcane_andre.fantasia_core.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class CombatConfig {

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue STAGGER_ENABLED;
    public static final ForgeConfigSpec.DoubleValue STAGGER_DAMAGE_FRACTION;
    public static final ForgeConfigSpec.IntValue STAGGER_WINDOW_TICKS;
    public static final ForgeConfigSpec.IntValue STAGGER_MAX_GAP_TICKS;
    public static final ForgeConfigSpec.IntValue STAGGER_MIN_HITS;
    public static final ForgeConfigSpec.IntValue STAGGER_DURATION_TICKS;
    public static final ForgeConfigSpec.IntValue STAGGER_BASE_PARRIES;
    public static final ForgeConfigSpec.DoubleValue STAGGER_HEALTH_PER_PARRY;
    public static final ForgeConfigSpec.DoubleValue STAGGER_DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.BooleanValue STAGGER_RIPOSTE_ENABLED;
    public static final ForgeConfigSpec.IntValue STAGGER_RIPOSTE_WINDOW_TICKS;
    public static final ForgeConfigSpec.BooleanValue PARRY_ENABLED;
    public static final ForgeConfigSpec.DoubleValue PARRY_CAPACITY;
    public static final ForgeConfigSpec.IntValue PARRY_RECHARGE_DELAY_TICKS;
    public static final ForgeConfigSpec.DoubleValue PARRY_RECHARGE_PER_HIT;
    public static final ForgeConfigSpec.DoubleValue PARRY_ATTACK_SPEED_BONUS;
    public static final ForgeConfigSpec.IntValue PARRY_ATTACK_SPEED_TICKS;
    public static final ForgeConfigSpec.DoubleValue PARRY_TIMING_PENALTY;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("stagger");
        STAGGER_ENABLED = builder.define("enabled", true);
        STAGGER_DAMAGE_FRACTION = builder.defineInRange("damage_fraction", 0.25, 0.01, 1.0);
        STAGGER_WINDOW_TICKS = builder.defineInRange("damage_window_ticks", 60, 1, 1200);
        STAGGER_MAX_GAP_TICKS = builder.defineInRange("max_gap_ticks", 20, 1, 1200);
        STAGGER_MIN_HITS = builder.defineInRange("min_hits", 3, 2, 100);
        STAGGER_DURATION_TICKS = builder.defineInRange("duration_ticks", 60, 1, 1200);
        STAGGER_BASE_PARRIES = builder.defineInRange("base_parries", 2, 1, 100);
        STAGGER_HEALTH_PER_PARRY = builder.defineInRange("health_per_extra_parry", 100.0, 1.0, 10000.0);
        STAGGER_DAMAGE_MULTIPLIER = builder.defineInRange("damage_multiplier", 1.25, 1.0, 10.0);
        STAGGER_RIPOSTE_ENABLED = builder.define("riposte_enabled", true);
        STAGGER_RIPOSTE_WINDOW_TICKS = builder.defineInRange("riposte_window_ticks", 40, 1, 1200);
        builder.pop();

        builder.push("parry");
        PARRY_ENABLED = builder.define("enabled", true);
        PARRY_CAPACITY = builder.defineInRange("capacity", 30.0, 1.0, 1000.0);
        PARRY_RECHARGE_DELAY_TICKS = builder.defineInRange("recharge_delay_ticks", 40, 1, 1200);
        PARRY_RECHARGE_PER_HIT = builder.defineInRange("recharge_per_hit", 2.0, 0.0, 100.0);
        PARRY_ATTACK_SPEED_BONUS = builder.defineInRange("attack_speed_bonus", 0.2, 0.0, 5.0);
        PARRY_ATTACK_SPEED_TICKS = builder.defineInRange("attack_speed_ticks", 40, 1, 1200);
        PARRY_TIMING_PENALTY = builder.defineInRange("timing_penalty_at_empty", 0.25, 0.0, 0.99);
        builder.pop();
        SPEC = builder.build();
    }
}
