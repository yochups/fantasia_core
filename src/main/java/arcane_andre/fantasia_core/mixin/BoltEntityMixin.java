package arcane_andre.fantasia_core.mixin;

import com.oblivioussp.spartanweaponry.entity.projectile.BoltEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BoltEntity.class, remap = false)
public abstract class BoltEntityMixin {

    @Shadow public abstract void initEntity(float baseDamage, float rangeMultiplier, float armorPiercingFactor, ItemStack boltStack);
    @Shadow protected abstract ItemStack m_7941_();
    @Shadow protected float baseDamage;
    @Shadow protected float rangeMultiplier;
    @Shadow protected float armorPiercingFactor;

    @Redirect(
            method = "m_7761_(Lnet/minecraft/world/entity/LivingEntity;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;m_7967_(Lnet/minecraft/world/entity/Entity;)Z"
            )
    )
    private boolean fantasia$preventLightningSpawning(Level instance, Entity entity) {
        if (entity instanceof LightningBolt) {
            return false;
        }
        return instance.addFreshEntity(entity);
    }

    @Inject(method = "m_7380_", at = @At("TAIL"))
    private void onAddAdditionalSaveData(CompoundTag compound, CallbackInfo ci) {
        ItemStack stack = this.m_7941_();
        if (stack != null && !stack.isEmpty()) {
            compound.put("BoltItemStack", stack.save(new CompoundTag()));
            compound.putFloat("BaseDamage", this.baseDamage);
            compound.putFloat("RangeMultiplier", this.rangeMultiplier);
            compound.putFloat("ArmorPiercingFactor", this.armorPiercingFactor);
        }
    }

    @Inject(method = "m_7378_", at = @At("TAIL"))
    private void onReadAdditionalSaveData(CompoundTag compound, CallbackInfo ci) {
        if (compound.contains("BoltItemStack", 10)) {
            ItemStack stack = ItemStack.of(compound.getCompound("BoltItemStack"));
            float bDmg = compound.getFloat("BaseDamage");
            float rMult = compound.getFloat("RangeMultiplier");
            float aPierce = compound.getFloat("ArmorPiercingFactor");

            this.initEntity(bDmg, rMult, aPierce, stack);
        }
    }

    @Inject(method = "writeSpawnData", at = @At("TAIL"))
    private void onWriteSpawnData(FriendlyByteBuf buffer, CallbackInfo ci) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;

        Entity owner = arrow.getOwner();
        buffer.writeBoolean(owner != null);
        if (owner != null) {
            buffer.writeUUID(owner.getUUID());
        }
    }

    @Inject(method = "readSpawnData", at = @At("TAIL"))
    private void onReadSpawnData(FriendlyByteBuf buffer, CallbackInfo ci) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;

        if (buffer.readBoolean()) {
            java.util.UUID ownerUUID = buffer.readUUID();
            Entity localOwner = arrow.level().getPlayerByUUID(ownerUUID);
            if (localOwner != null) {
                arrow.setOwner(localOwner);
            }
        }
    }
}