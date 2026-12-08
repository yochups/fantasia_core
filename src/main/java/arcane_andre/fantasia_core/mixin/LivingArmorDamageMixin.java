package arcane_andre.fantasia_core.mixin;

import net.miauczel.legendary_monsters.config.ModConfig;
import net.minecraftforge.common.ForgeConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.Pets.knights.FLivingArmorEntity", remap = false)
public class LivingArmorDamageMixin {

    @Redirect(method = "AreaAttack", at = @At(value = "FIELD",
            target = "Lnet/miauczel/legendary_monsters/config/ModConfig$MobConfig;TamableKnightHealthMultiplier:Lnet/minecraftforge/common/ForgeConfigSpec$DoubleValue;"),
            remap = false)
    private ForgeConfigSpec.DoubleValue fantasia$useDamageMultiplier(ModConfig.MobConfig config) {
        return config.TamableKnightDamageMutliplier;
    }
}
