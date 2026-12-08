package arcane_andre.fantasia_core.mixin;

import arcane_andre.fantasia_core.compat.LegendaryMonstersDamage;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = {
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.ChorusBreathEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.FireBreath"
}, remap = false)
public class LegendaryBreathDamageMixin {

    @Redirect(method = "hitEntities", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
            require = 0, remap = false)
    private boolean fantasia$scaleLivingDamage(LivingEntity target, DamageSource source, float amount) {
        return target.hurt(source, LegendaryMonstersDamage.scale(source, (Entity) (Object) this, amount));
    }

    @Redirect(method = "hitEntities", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
            require = 0, remap = false)
    private boolean fantasia$scaleEntityDamage(Entity target, DamageSource source, float amount) {
        return target.hurt(source, LegendaryMonstersDamage.scale(source, (Entity) (Object) this, amount));
    }
}
