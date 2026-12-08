package arcane_andre.fantasia_core.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.kingsandmonsters.world.OgreMerchantSpawnManager", remap = false)
public class KingsAndMonstersMerchantMixin {

    @Inject(method = "onServerTick", at = @At("HEAD"), cancellable = true, remap = false)
    private static void fantasia$disableMerchantVisits(CallbackInfo ci) {
        ci.cancel();
    }
}
