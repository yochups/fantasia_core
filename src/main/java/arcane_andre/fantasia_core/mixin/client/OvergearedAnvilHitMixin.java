package arcane_andre.fantasia_core.mixin.client;

import arcane_andre.fantasia_core.client.event.ScreenShakeEvents;
import net.stirdrem.overgeared.client.AnvilMinigameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AnvilMinigameEvents.class, remap = false)
public abstract class OvergearedAnvilHitMixin {

    @Inject(method = "handleHit", at = @At("HEAD"))
    private static void fantasia$shakeAnvil(CallbackInfoReturnable<String> cir) {
        ScreenShakeEvents.start(0.4F, 6);
    }
}
