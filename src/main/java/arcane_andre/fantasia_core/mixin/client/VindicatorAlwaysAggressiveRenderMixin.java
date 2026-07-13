package arcane_andre.fantasia_core.mixin.client;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Vindicator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public class VindicatorAlwaysAggressiveRenderMixin {

    @Inject(method = "isAggressive", at = @At("HEAD"), cancellable = true)
    private void fakeAggressiveForRender(CallbackInfoReturnable<Boolean> cir) {
        Mob mob = (Mob) (Object) this;

        if (mob instanceof Vindicator vindicator) {

            if (vindicator.level().isClientSide() && !vindicator.getMainHandItem().isEmpty()) {

                cir.setReturnValue(true);
            }
        }
    }
}