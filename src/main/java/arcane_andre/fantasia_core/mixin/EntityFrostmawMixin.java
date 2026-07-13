package arcane_andre.fantasia_core.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import com.bobmowzie.mowziesmobs.server.entity.frostmaw.EntityFrostmaw;

@Mixin(EntityFrostmaw.class)
public abstract class EntityFrostmawMixin {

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