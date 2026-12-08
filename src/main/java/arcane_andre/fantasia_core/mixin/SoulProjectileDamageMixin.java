package arcane_andre.fantasia_core.mixin;

import arcane_andre.fantasia_core.compat.LegendaryMonstersDamage;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = {
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.SoulTridentEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.SoulJavelinEntity"
}, remap = false)
public class SoulProjectileDamageMixin {

    @ModifyArg(method = "m_5790_", at = @At(value = "INVOKE",
            target = "Lnet/miauczel/legendary_monsters/util/MathUtils;entityBasedHpDamage(Lnet/minecraft/world/entity/LivingEntity;F)F"),
            index = 1, remap = false)
    private float fantasia$removeHealthBonus(float percentage) {
        return percentage == 3.0F ? 0.0F : percentage;
    }

    @Redirect(method = "m_5790_", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
            remap = false)
    private boolean fantasia$scaleSoulDamage(Entity target, DamageSource source, float amount) {
        return target.hurt(source, LegendaryMonstersDamage.scale(source, amount));
    }
}
