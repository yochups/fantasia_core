package arcane_andre.fantasia_core.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class ClientConfig {

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue SCREEN_SHAKE;
    public static final ForgeConfigSpec.DoubleValue SCREEN_SHAKE_STRENGTH;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        SCREEN_SHAKE = builder.define("screen_shake", true);
        SCREEN_SHAKE_STRENGTH = builder.defineInRange("screen_shake_strength", 1.0, 0.0, 5.0);
        SPEC = builder.build();
    }
}
