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
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.BigShulkerBulletEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.ThrownEntity.LinearEntityThrownEntity"
}, remap = false)
public class ShulkerProjectileDamageMixin {

    @Redirect(method = "AreaAttack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
            remap = false)
    private boolean fantasia$scaleHealthDamage(LivingEntity target, DamageSource source, float amount) {
        float bonus = target.getMaxHealth() * 0.01F;
        return target.hurt(source, amount - bonus + LegendaryMonstersDamage.scale(source, bonus));
    }
}
