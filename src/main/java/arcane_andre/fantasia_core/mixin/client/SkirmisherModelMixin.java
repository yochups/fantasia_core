package arcane_andre.fantasia_core.mixin.client;

import com.izofar.takesapillage.entity.Skirmisher;
import dev.kosmx.playerAnim.impl.animation.AnimationApplier;
import me.Thelnfamous1.mobplayeranimator.api.PlayerAnimatorHelper;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.izofar.takesapillage.client.model.SkirmisherModel", remap = false)
public class SkirmisherModelMixin {

    @Shadow @Final private ModelPart head;
    @Shadow @Final private ModelPart body;
    @Shadow @Final private ModelPart left_arm;
    @Shadow @Final private ModelPart right_arm;
    @Shadow @Final private ModelPart left_leg;
    @Shadow @Final private ModelPart right_leg;

    @Inject(method = "setupAnim", at = @At("TAIL"), remap = false)
    private void fantasia$applyCombatAnimation(Skirmisher skirmisher, float limbSwing, float limbSwingAmount,
                                               float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        AnimationApplier animation = PlayerAnimatorHelper.getAnimation(skirmisher);
        if (animation != null && animation.isActive()) {
            animation.updatePart("head", head);
            animation.updatePart("torso", body);
            animation.updatePart("leftArm", left_arm);
            animation.updatePart("rightArm", right_arm);
            animation.updatePart("leftLeg", left_leg);
            animation.updatePart("rightLeg", right_leg);
        }
    }
}
