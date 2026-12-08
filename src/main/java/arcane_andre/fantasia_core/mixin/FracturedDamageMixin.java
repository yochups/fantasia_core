package arcane_andre.fantasia_core.mixin;

import net.miauczel.legendary_monsters.config.ModConfig;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.CollapsedKingdom.Fractured.FracturedEntity", remap = false)
public class FracturedDamageMixin {

    @Redirect(method = "SideAreaAttack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
            remap = false)
    private boolean fantasia$scaleDamage(LivingEntity target, DamageSource source, float amount) {
        double multiplier = ModConfig.MOB_CONFIG.FracturedDamageMutliplier.get();
        return target.hurt(source, (float) ((amount - multiplier) * multiplier));
    }
}
