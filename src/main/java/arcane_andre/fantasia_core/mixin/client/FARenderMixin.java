package arcane_andre.fantasia_core.mixin.client;

import net.kenddie.fantasyarmor.client.armor.render.lib.FARenderEventHandler;
import net.minecraftforge.client.event.RenderPlayerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = FARenderEventHandler.class, remap = false)
public class FARenderMixin {

    @Inject(method = "onRenderPlayerPre", at = @At("HEAD"), cancellable = true)
    private static void fantasia$preventArmHiding(RenderPlayerEvent.Pre event, CallbackInfo ci) {
        ci.cancel();
    }
}