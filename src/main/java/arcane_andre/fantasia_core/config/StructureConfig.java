package arcane_andre.fantasia_core.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public class StructureConfig {

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.IntValue INNER_RADIUS;
    public static final ForgeConfigSpec.IntValue OUTER_RADIUS;
    public static final ForgeConfigSpec.IntValue BORDER_MARGIN;
    public static final ForgeConfigSpec.IntValue CANDIDATE_COUNT;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> RINGS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("unique_structures");
        ENABLED = builder.define("enabled", true);
        INNER_RADIUS = builder.defineInRange("inner_radius", 2000, 0, 30000000);
        OUTER_RADIUS = builder.defineInRange("outer_radius", 6000, 0, 30000000);
        BORDER_MARGIN = builder.defineInRange("border_margin", 256, 0, 30000000);
        CANDIDATE_COUNT = builder.defineInRange("candidate_count", 32, 1, 256);
        RINGS = builder.defineList("rings", List.of(), value -> value instanceof String);
        builder.pop();
        SPEC = builder.build();
    }
}
