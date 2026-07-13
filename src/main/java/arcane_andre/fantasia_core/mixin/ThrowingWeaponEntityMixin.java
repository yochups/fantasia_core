package arcane_andre.fantasia_core.mixin;

import com.oblivioussp.spartanweaponry.entity.projectile.ThrowingWeaponEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ThrowingWeaponEntity.class, remap = false)
public abstract class ThrowingWeaponEntityMixin {

    @Shadow public abstract ItemStack getWeaponItem();
    @Shadow public abstract void setWeapon(ItemStack weaponStack);

    @Inject(method = "m_7378_", at = @At("TAIL"))
    private void onReadAdditionalSaveData(CompoundTag compound, CallbackInfo ci) {
        if (compound.contains("Weapon", 10)) {
            ItemStack stack = ItemStack.of(compound.getCompound("Weapon"));
            this.setWeapon(stack);
        }
    }

    @Inject(method = "m_7380_", at = @At("TAIL"))
    private void onAddAdditionalSaveData(CompoundTag compound, CallbackInfo ci) {
        ItemStack stack = this.getWeaponItem();
        if (stack != null && !stack.isEmpty()) {
            compound.put("Weapon", stack.save(new CompoundTag()));
        }
    }

    @Inject(method = "writeSpawnData", at = @At("TAIL"))
    private void onWriteSpawnData(FriendlyByteBuf buffer, CallbackInfo ci) {

        net.minecraft.world.entity.projectile.AbstractArrow arrow = (net.minecraft.world.entity.projectile.AbstractArrow) (Object) this;

        net.minecraft.world.entity.Entity owner = arrow.getOwner();
        buffer.writeBoolean(owner != null);
        if (owner != null) {
            buffer.writeUUID(owner.getUUID());
        }
    }

    @Inject(method = "readSpawnData", at = @At("TAIL"))
    private void onReadSpawnData(FriendlyByteBuf additionalData, CallbackInfo ci) {
        net.minecraft.world.entity.projectile.AbstractArrow arrow = (net.minecraft.world.entity.projectile.AbstractArrow) (Object) this;

        if (additionalData.readBoolean()) {
            java.util.UUID ownerUUID = additionalData.readUUID();
            net.minecraft.world.entity.Entity localOwner = arrow.level().getPlayerByUUID(ownerUUID);
            if (localOwner != null) {
                arrow.setOwner(localOwner);
            }
        }
    }
}