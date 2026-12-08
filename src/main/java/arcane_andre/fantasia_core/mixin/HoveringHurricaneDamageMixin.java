package arcane_andre.fantasia_core.mixin;

import net.miauczel.legendary_monsters.config.ModConfig;
import net.minecraftforge.common.ForgeConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.CloudyTemple.HoveringHurricaneEntity", remap = false)
public class HoveringHurricaneDamageMixin {

    @Redirect(method = "AreaAttack", at = @At(value = "FIELD",
            target = "Lnet/miauczel/legendary_monsters/config/ModConfig$MobConfig;StratlingDamageMultiplier:Lnet/minecraftforge/common/ForgeConfigSpec$DoubleValue;"),
            remap = false)
    private ForgeConfigSpec.DoubleValue fantasia$useHurricaneMultiplier(ModConfig.MobConfig config) {
        return config.HoveringHurricaneDamageMutliplier;
    }
}
