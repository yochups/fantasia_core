package arcane_andre.fantasia_core.compat;

import net.miauczel.legendary_monsters.config.ModConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.registries.ForgeRegistries;

public class LegendaryMonstersDamage {

    public static float scale(DamageSource source, float amount) {
        return scale(source, null, amount);
    }

    public static float scale(DamageSource source, Entity projectile, float amount) {
        Entity attacker = source.getEntity();
        if (!(attacker instanceof Mob) && projectile instanceof Projectile shot) {
            attacker = shot.getOwner();
        }
        return scale(attacker, amount);
    }

    public static float scale(Entity attacker, float amount) {
        return (float) (amount * multiplier(attacker));
    }

    public static float scaleOffset(DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (attacker == null) {
            return amount;
        }

        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(attacker.getType());
        if (id == null || !id.getNamespace().equals("legendary_monsters")) {
            return amount;
        }

        double base = switch (id.getPath()) {
            case "chorusling" -> 5.0;
            case "frostbitten_golem", "overgrown_colossus", "withered_abomination" -> 14.0;
            case "dune_sentinel" -> 16.0;
            case "skeletosaurus" -> 9.5;
            default -> 0.0;
        };
        double multiplier = multiplier(attacker);
        return (float) (base * multiplier + (amount - base * multiplier) * multiplier);
    }

    private static double multiplier(Entity attacker) {
        if (attacker == null) {
            return 1.0;
        }

        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(attacker.getType());
        if (id == null || !id.getNamespace().equals("legendary_monsters")) {
            return 1.0;
        }

        double multiplier = switch (id.getPath()) {
            case "chorusling" -> ModConfig.MOB_CONFIG.ChoruslingDamageMultiplier.get();
            case "stratling" -> ModConfig.MOB_CONFIG.StratlingDamageMultiplier.get();
            case "endersent" -> ModConfig.MOB_CONFIG.EndersentDamageMultiplier.get();
            case "spiky_bug" -> ModConfig.MOB_CONFIG.SpikyBugDamageMultiplier.get();
            case "ambusher" -> ModConfig.MOB_CONFIG.AmbusherDamageMultiplier.get();
            case "ancient_guardian" -> ModConfig.MOB_CONFIG.AncientGuardianDamageMultiplier.get();
            case "haunted_knight" -> ModConfig.MOB_CONFIG.HauntedKnightDamageMutliplier.get();
            case "haunted_guard" -> ModConfig.MOB_CONFIG.HauntedGuardDamageMutliplier.get();
            case "fractured_apostle" -> ModConfig.MOB_CONFIG.FracturedApostleDamageMutliplier.get();
            case "fractured" -> ModConfig.MOB_CONFIG.FracturedDamageMutliplier.get();
            case "posessed_paladin" -> ModConfig.MOB_CONFIG.PosessedPaladinDamageMutliplier.get();
            case "overgrown_colossus" -> ModConfig.MOB_CONFIG.OvergrownColosussDamageMutliplier.get();
            case "cloud_golem" -> ModConfig.MOB_CONFIG.CloudGolemDamageMutliplier.get();
            case "resurrected_knight" -> ModConfig.MOB_CONFIG.ResurrectedKnightDamageMultiplier.get();
            case "beheaded_knight" -> ModConfig.MOB_CONFIG.BeheadedKnightDamageMultiplier.get();
            case "frostbitten_golem" -> ModConfig.MOB_CONFIG.FrostbittenGolemDamageMutliplier.get();
            case "dune_sentinel" -> ModConfig.MOB_CONFIG.DuneSentinelDamageMutliplier.get();
            case "mossy_golem" -> ModConfig.MOB_CONFIG.MossyGolemDamageMutliplier.get();
            case "bomber" -> ModConfig.MOB_CONFIG.BomberDamageMutliplier.get();
            case "skeletosaurus" -> ModConfig.MOB_CONFIG.SkeletosaurusDamageMutliplier.get();
            case "lava_eater" -> ModConfig.MOB_CONFIG.LavaEaterDamageMutliplier.get();
            case "warped_fungussus" -> ModConfig.MOB_CONFIG.WarpedFungussusDamageMutliplier.get();
            case "withered_abomination" -> ModConfig.MOB_CONFIG.WitheredAbominationDamageMutliplier.get();
            case "shulker_mimic" -> ModConfig.MOB_CONFIG.ShulkerMimicDamageMutliplier.get();
            case "hovering_hurricane" -> ModConfig.MOB_CONFIG.HoveringHurricaneDamageMutliplier.get();
            case "wandering_eye" -> ModConfig.MOB_CONFIG.WanderingEyeDamageMutliplier.get();
            case "the_obliterator", "the_obliterator_clone", "the_obliterator_clone_armed" ->
                    ModConfig.MOB_CONFIG.TheObliteratorDamageMutliplier.get();
            case "flameborn_guard" -> ModConfig.MOB_CONFIG.FlamebornGuardDamageMutliplier.get();
            case "flameborn_warrior" -> ModConfig.MOB_CONFIG.FlamebornWarriorDamageMutliplier.get();
            case "annihilation_pursuer" -> ModConfig.MOB_CONFIG.AnnihilationPursuerDamageMutliplier.get();
            case "flame_drifter" -> ModConfig.MOB_CONFIG.FlameDrifterDamageMutliplier.get();
            case "skeloraptor" -> ModConfig.MOB_CONFIG.SkeloraptorDamageMultiplier.get();
            default -> 1.0;
        };
        return multiplier;
    }
}
