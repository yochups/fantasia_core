package arcane_andre.fantasia_core.mixin;

import arcane_andre.fantasia_core.compat.LegendaryMonstersDamage;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = {
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.OriginClasses.IAnimatedMonster",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.CloudGolem.Cloud_GolemEntity"
}, remap = false)
public class LegendaryBlockDamageMixin {

    @Redirect(method = "SpawnDamagingBlocks", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
            remap = false)
    private boolean fantasia$scaleDamage(LivingEntity target, DamageSource source, float amount) {
        return target.hurt(source, LegendaryMonstersDamage.scale(source, amount));
    }
}
