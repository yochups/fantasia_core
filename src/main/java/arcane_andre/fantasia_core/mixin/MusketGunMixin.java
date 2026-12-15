package arcane_andre.fantasia_core.mixin;

import arcane_andre.fantasia_core.event.PointBlankStaggerEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "ewewukek.musketmod.GunItem", remap = false)
public class MusketGunMixin {

    @Redirect(method = "fire(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;m_7967_(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean fantasia$markStaggerBullet(Level level, Entity bullet, LivingEntity shooter,
                                                 ItemStack gun, Vec3 direction, Vec3 smokeOffset) {
        if (PointBlankStaggerEvents.isGun(gun)) {
            bullet.getPersistentData().putBoolean(PointBlankStaggerEvents.STAGGER_BULLET, true);
        }
        return level.addFreshEntity(bullet);
    }
}
