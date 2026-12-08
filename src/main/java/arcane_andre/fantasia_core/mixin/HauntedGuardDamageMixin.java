package arcane_andre.fantasia_core.mixin;

import net.miauczel.legendary_monsters.config.ModConfig;
import net.minecraftforge.common.ForgeConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.Pets.knights.FHauntedGuardEntity", remap = false)
public class HauntedGuardDamageMixin {

    @Redirect(method = "AreaAttack", at = @At(value = "FIELD",
            target = "Lnet/miauczel/legendary_monsters/config/ModConfig$MobConfig;HauntedKnightDamageMutliplier:Lnet/minecraftforge/common/ForgeConfigSpec$DoubleValue;"),
            require = 0, remap = false)
    private ForgeConfigSpec.DoubleValue fantasia$useGuardMultiplier(ModConfig.MobConfig config) {
        return config.TamableGuardDamageMutliplier;
    }

    @Redirect(method = "StraightLineAreaAttack", at = @At(value = "FIELD",
            target = "Lnet/miauczel/legendary_monsters/config/ModConfig$MobConfig;HauntedKnightDamageMutliplier:Lnet/minecraftforge/common/ForgeConfigSpec$DoubleValue;"),
            require = 0, remap = false)
    private ForgeConfigSpec.DoubleValue fantasia$useGuardLineMultiplier(ModConfig.MobConfig config) {
        return config.TamableGuardDamageMutliplier;
    }
}
