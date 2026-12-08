package arcane_andre.fantasia_core.mixin;

import arcane_andre.fantasia_core.compat.LegendaryMonstersDamage;
import net.miauczel.legendary_monsters.config.ModConfig;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.ShulkerTower.Shulker_MimicEntity", remap = false)
public abstract class ShulkerMimicDamageMixin {

    @Shadow public abstract float damageNerf();

    @Redirect(method = "SpawnDamagingBlocks", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
            remap = false)
    private boolean fantasia$scaleDamage(LivingEntity target, DamageSource source, float amount) {
        return target.hurt(source, LegendaryMonstersDamage.scale(source, amount));
    }

    @Redirect(method = "Grab", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
            remap = false)
    private boolean fantasia$scaleGrab(LivingEntity target, DamageSource source, float amount) {
        double paladinMultiplier = ModConfig.MOB_CONFIG.PosessedPaladinDamageMutliplier.get();
        double mimicMultiplier = ModConfig.MOB_CONFIG.ShulkerMimicDamageMutliplier.get();
        float nerf = damageNerf();
        return target.hurt(source, (float) ((amount + nerf * paladinMultiplier - nerf) * mimicMultiplier));
    }

    @Redirect(method = "SideGrab", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
            remap = false)
    private boolean fantasia$scaleSideGrab(LivingEntity target, DamageSource source, float amount) {
        double stratlingMultiplier = ModConfig.MOB_CONFIG.StratlingDamageMultiplier.get();
        double mimicMultiplier = ModConfig.MOB_CONFIG.ShulkerMimicDamageMutliplier.get();
        float nerf = damageNerf();
        return target.hurt(source, (float) ((amount + nerf * stratlingMultiplier - nerf) * mimicMultiplier));
    }
}
