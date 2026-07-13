package arcane_andre.fantasia_core.mixin;

import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Vindicator.class)
public abstract class VindicatorMixin {

    @Inject(
            method = "getArmPose",
            at = @At("HEAD"),
            cancellable = true
    )
    private void forceNeutralPose(CallbackInfoReturnable<IllagerArmPose> cir) {
        cir.setReturnValue(IllagerArmPose.NEUTRAL);
    }
}