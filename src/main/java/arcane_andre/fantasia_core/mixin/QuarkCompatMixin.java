package arcane_andre.fantasia_core.mixin;

import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.enchantmentcontrol.common.compat.QuarkCompat", remap = false)
public class QuarkCompatMixin {

    @Redirect(method = "initialize", at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;info(Ljava/lang/String;)V"), remap = false)
    private void fantasia$quietQuarkDetection(Logger logger, String message) {
    }
}
