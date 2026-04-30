package arcane_andre.fantasia_core.mixin;

import com.oblivioussp.spartanweaponry.entity.projectile.BoltEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = BoltEntity.class, remap = false)
public abstract class BoltEntityMixin {

    @Redirect(
            method = "m_7761_(Lnet/minecraft/world/entity/LivingEntity;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;m_7967_(Lnet/minecraft/world/entity/Entity;)Z"
            )
    )
    private boolean fantasia$cancelLightning(Level instance, Entity entity) {
        if (entity instanceof LightningBolt) {
            return false;
        }

        return instance.addFreshEntity(entity);
    }
}