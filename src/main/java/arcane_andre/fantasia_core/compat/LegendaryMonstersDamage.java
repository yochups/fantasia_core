package arcane_andre.fantasia_core.compat;

import net.miauczel.legendary_monsters.config.ModConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.registries.ForgeRegistries;

public class LegendaryMonstersDamage {

    public static float scale(DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (attacker == null) {
            return amount;
        }

        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(attacker.getType());
        if (id == null || !id.getNamespace().equals("legendary_monsters")) {
            return amount;
        }

        double multiplier = switch (id.getPath()) {
            case "posessed_paladin" -> ModConfig.MOB_CONFIG.PosessedPaladinDamageMutliplier.get();
            case "resurrected_knight" -> ModConfig.MOB_CONFIG.ResurrectedKnightDamageMultiplier.get();
            case "beheaded_knight" -> ModConfig.MOB_CONFIG.BeheadedKnightDamageMultiplier.get();
            case "frostbitten_golem" -> ModConfig.MOB_CONFIG.FrostbittenGolemDamageMutliplier.get();
            default -> 1.0;
        };
        return (float) (amount * multiplier);
    }
}
