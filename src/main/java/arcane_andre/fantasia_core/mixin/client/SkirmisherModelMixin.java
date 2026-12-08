package arcane_andre.fantasia_core.mixin.client;

import com.izofar.takesapillage.entity.Skirmisher;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.kosmx.playerAnim.core.impl.AnimationProcessor;
import dev.kosmx.playerAnim.core.util.SetableSupplier;
import dev.kosmx.playerAnim.impl.IMutableModel;
import me.Thelnfamous1.mobplayeranimator.api.FirstPersonTracker;
import me.Thelnfamous1.mobplayeranimator.api.HumanoidModelAccess;
import me.Thelnfamous1.mobplayeranimator.api.PlayerAnimatorHelper;
import me.Thelnfamous1.mobplayeranimator.api.part.HumanoidBodyPose;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Pseudo
@Mixin(targets = "com.izofar.takesapillage.client.model.SkirmisherModel", remap = false)
public class SkirmisherModelMixin implements HumanoidModelAccess, IMutableModel, FirstPersonTracker {

    @Shadow @Final private ModelPart head;
    @Shadow @Final private ModelPart body;
    @Shadow @Final private ModelPart left_arm;
    @Shadow @Final private ModelPart right_arm;
    @Shadow @Final private ModelPart left_leg;
    @Shadow @Final private ModelPart right_leg;

    @Unique private HumanoidBodyPose fantasia$initialPose;
    @Unique private SetableSupplier<AnimationProcessor> fantasia$animation = new SetableSupplier<>();
    @Unique private boolean fantasia$firstPersonNext;

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void fantasia$init(ModelPart root, CallbackInfo ci) {
        PlayerAnimatorHelper.initBend(root, this);
        PlayerAnimatorHelper.initEmoteSupplier(this, fantasia$animation);
        fantasia$initialPose = new HumanoidBodyPose(head.storePose(), body.storePose(), left_arm.storePose(),
                right_arm.storePose(), left_leg.storePose(), right_leg.storePose());
    }

    @Inject(method = "setupAnim", at = @At("HEAD"), remap = false)
    private void fantasia$resetPose(Skirmisher skirmisher, float limbSwing, float limbSwingAmount,
                                    float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        PlayerAnimatorHelper.setDefaultPivot(this);
    }

    @Redirect(method = "setupAnim", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/AnimationUtils;m_102091_(Lnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/world/entity/Mob;FF)V"),
            remap = false)
    private void fantasia$skipVanillaSwing(ModelPart rightArm, ModelPart leftArm, Mob mob, float attackTime, float ageInTicks) {
        if (!PlayerAnimatorHelper.isAnimating(mob)) {
            AnimationUtils.swingWeaponDown(rightArm, leftArm, mob, attackTime, ageInTicks);
        }
    }

    @Inject(method = "setupAnim", at = @At("TAIL"), remap = false)
    private void fantasia$applyCombatAnimation(Skirmisher skirmisher, float limbSwing, float limbSwingAmount,
                                               float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        PlayerAnimatorHelper.setEmote(this, PlayerAnimatorHelper.getAnimation(skirmisher));
    }

    @Inject(method = "m_7695_", at = @At("HEAD"), cancellable = true, remap = false)
    private void fantasia$renderBend(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                                     float red, float green, float blue, float alpha, CallbackInfo ci) {
        if (PlayerAnimatorHelper.bendRenderToBuffer(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha,
                fantasia$animation, List.of(head), List.of(body, left_arm, right_arm, left_leg, right_leg))) {
            ci.cancel();
        }
    }

    @Override
    public ModelPart mobplayeranimator$getHead() {
        return head;
    }

    @Override
    public ModelPart mobplayeranimator$getHat() {
        return head.getChild("hat");
    }

    @Override
    public ModelPart mobplayeranimator$getBody() {
        return body;
    }

    @Override
    public ModelPart mobplayeranimator$getLeftArm() {
        return left_arm;
    }

    @Override
    public ModelPart mobplayeranimator$getRightArm() {
        return right_arm;
    }

    @Override
    public ModelPart mobplayeranimator$getLeftLeg() {
        return left_leg;
    }

    @Override
    public ModelPart mobplayeranimator$getRightLeg() {
        return right_leg;
    }

    @Override
    public HumanoidBodyPose mobplayeranimator$getInitialBodyPose() {
        return fantasia$initialPose;
    }

    @Override
    public void setEmoteSupplier(SetableSupplier<AnimationProcessor> supplier) {
        fantasia$animation = supplier;
    }

    @Override
    public SetableSupplier<AnimationProcessor> getEmoteSupplier() {
        return fantasia$animation;
    }

    @Override
    public boolean mobplayeranimator$isFirstPersonNext() {
        return fantasia$firstPersonNext;
    }

    @Override
    public void mobplayeranimator$setFirstPersonNext(boolean value) {
        fantasia$firstPersonNext = value;
    }
}
