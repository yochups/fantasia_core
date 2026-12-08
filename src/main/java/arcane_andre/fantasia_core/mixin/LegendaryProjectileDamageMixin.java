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
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.AnnihilationBombEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.BigShulkerBulletEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.BombEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.ChorusEnergyBulletEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.Chorus_BombEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.FlameRocketEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.FlyingArmorEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.GravityBigShulkerEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.ThrownAnnihilationBottle",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.ThrownGoldenHalbert",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.ThrownHalbert",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.ThrownPhantomDaggerEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.ThrownResurrectedJavelin",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.ThrownEntity.EntityThrownEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.ThrownEntity.LinearEntityThrownEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.ThrownEntity.ThrownResurrectedKnightEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.TrackingBombEntity"
}, remap = false)
public class LegendaryProjectileDamageMixin {

    @Redirect(method = "m_5790_", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
            require = 0, remap = false)
    private boolean fantasia$scaleEntityDamage(Entity target, DamageSource source, float amount) {
        return target.hurt(source, LegendaryMonstersDamage.scale(source, (Entity) (Object) this, amount));
    }

    @Redirect(method = "m_5790_", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
            require = 0, remap = false)
    private boolean fantasia$scaleLivingDamage(LivingEntity target, DamageSource source, float amount) {
        return target.hurt(source, LegendaryMonstersDamage.scale(source, (Entity) (Object) this, amount));
    }
}
