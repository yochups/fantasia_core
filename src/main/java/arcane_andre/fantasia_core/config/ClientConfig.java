package arcane_andre.fantasia_core.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class ClientConfig {

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue SCREEN_SHAKE;
    public static final ForgeConfigSpec.DoubleValue SCREEN_SHAKE_STRENGTH;
    public static final ForgeConfigSpec.DoubleValue DASH_STRENGTH;
    public static final ForgeConfigSpec.DoubleValue ROLL_STRENGTH;
    public static final ForgeConfigSpec.IntValue DASH_DOUBLE_TAP_TICKS;
    public static final ForgeConfigSpec.IntValue DASH_MIN_TAP_TICKS;
    public static final ForgeConfigSpec.IntValue DASH_COOLDOWN_TICKS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        SCREEN_SHAKE = builder.define("screen_shake", true);
        SCREEN_SHAKE_STRENGTH = builder.defineInRange("screen_shake_strength", 1.0, 0.0, 5.0);
        builder.push("combat_roll");
        DASH_STRENGTH = builder.defineInRange("dash_strength", 0.32, 0.0, 5.0);
        ROLL_STRENGTH = builder.defineInRange("roll_strength", 0.75, 0.0, 5.0);
        DASH_DOUBLE_TAP_TICKS = builder.defineInRange("double_tap_ticks", 20, 1, 100);
        DASH_MIN_TAP_TICKS = builder.defineInRange("min_tap_ticks", 10, 0, 100);
        DASH_COOLDOWN_TICKS = builder.defineInRange("dash_cooldown_ticks", 12, 0, 100);
        builder.pop();
        SPEC = builder.build();
    }
}
