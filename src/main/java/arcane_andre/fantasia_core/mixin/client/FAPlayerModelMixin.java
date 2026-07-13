package arcane_andre.fantasia_core.mixin.client;

import net.kenddie.fantasyarmor.item.armor.FAArmorItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class FAPlayerModelMixin<T extends LivingEntity> {

    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;

    @Inject(
            method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V",
            at = @At("TAIL")
    )
    private void fantasia$reverseArmHiding(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
        if ((Object) this instanceof PlayerModel<?> playerModel) {

            ItemStack chestItem = entity.getItemBySlot(EquipmentSlot.CHEST);

            if (!chestItem.isEmpty() && chestItem.getItem() instanceof FAArmorItem) {
                LocalPlayer localPlayer = net.minecraft.client.Minecraft.getInstance().player;

                if (entity != localPlayer) {

                    this.rightArm.visible = false;
                    this.leftArm.visible = false;
                    if (playerModel.rightSleeve != null) playerModel.rightSleeve.visible = false;
                    if (playerModel.leftSleeve != null) playerModel.leftSleeve.visible = false;
                } else {
                    boolean isFirstPerson = Minecraft.getInstance().options.getCameraType().isFirstPerson();
                    boolean isScreenOpen = Minecraft.getInstance().screen != null;

                    if (isFirstPerson && !isScreenOpen) {

                        this.rightArm.visible = true;
                        this.leftArm.visible = true;
                        if (playerModel.rightSleeve != null) playerModel.rightSleeve.visible = true;
                        if (playerModel.leftSleeve != null) playerModel.leftSleeve.visible = true;
                    } else {

                        this.rightArm.visible = false;
                        this.leftArm.visible = false;
                        if (playerModel.rightSleeve != null) playerModel.rightSleeve.visible = false;
                        if (playerModel.leftSleeve != null) playerModel.leftSleeve.visible = false;
                    }
                }
            }
        }
    }
}