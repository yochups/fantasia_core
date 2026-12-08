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
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.Chorusling.ChoruslingEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.Frostbitten_GolemEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.Overgrown_colossusEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.RuinedPyramid.DuneSentinelEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.SkeletosaurusEntity",
        "net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.Withered_AbominationEntity"
}, remap = false)
public class LegendaryMeleeDamageMixin {

    @Redirect(method = "attackTargets", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
            remap = false)
    private boolean fantasia$scaleAddedDamage(LivingEntity target, DamageSource source, float amount) {
        return target.hurt(source, LegendaryMonstersDamage.scaleOffset(source, amount));
    }
}
