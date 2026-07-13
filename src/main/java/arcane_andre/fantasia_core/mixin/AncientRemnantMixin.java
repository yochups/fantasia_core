package arcane_andre.fantasia_core.mixin;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Ancient_Remnant.Ancient_Remnant_Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Ancient_Remnant_Entity.class)
public abstract class AncientRemnantMixin {

    @Redirect(
            method = "m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/damagesource/DamageSource;m_7640_()Lnet/minecraft/world/entity/Entity;"
            ),
            remap = false
    )

    private Entity fantasia$allowArrowDamage(DamageSource source) {
        Entity entity = source.getDirectEntity();

        if (entity instanceof AbstractArrow) {
            return null;
        }

        return entity;
    }
}