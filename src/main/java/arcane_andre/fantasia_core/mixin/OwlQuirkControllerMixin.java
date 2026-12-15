package arcane_andre.fantasia_core.mixin;

import net.joefoxe.hexerei.client.renderer.entity.custom.ai.owl.Quirk;
import net.joefoxe.hexerei.client.renderer.entity.custom.ai.owl.QuirkController;
import net.joefoxe.hexerei.client.renderer.entity.custom.ai.owl.QuirkRegistry;
import net.joefoxe.hexerei.client.renderer.entity.custom.ai.owl.quirks.FavoriteBlockQuirk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = QuirkController.class, remap = false)
public class OwlQuirkControllerMixin {

    @Inject(method = "addQuirk", at = @At("HEAD"), cancellable = true)
    private void fantasia$skipFavoriteBlock(Quirk quirk, CallbackInfo ci) {
        if (quirk instanceof FavoriteBlockQuirk) {
            ci.cancel();
        }
    }

    @Redirect(method = "read", at = @At(value = "INVOKE",
            target = "Lnet/joefoxe/hexerei/client/renderer/entity/custom/ai/owl/QuirkRegistry;getQuirkByName(Ljava/lang/String;)Lnet/joefoxe/hexerei/client/renderer/entity/custom/ai/owl/Quirk;"))
    private Quirk fantasia$skipSavedFavoriteBlock(String name) {
        return name.equals("FavoriteBlockQuirk") ? null : QuirkRegistry.getQuirkByName(name);
    }
}
