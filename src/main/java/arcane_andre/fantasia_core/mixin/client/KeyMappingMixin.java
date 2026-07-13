package arcane_andre.fantasia_core.mixin.client;

import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.Map;

@Mixin(KeyMapping.class)
public class KeyMappingMixin {

    @Shadow private static Map<String, KeyMapping> ALL;

    @Inject(method = "<init>(Ljava/lang/String;Lcom/mojang/blaze3d/platform/InputConstants$Type;ILjava/lang/String;)V", at = @At("RETURN"))
    private void fantasia$completelyRemovePlayerEXKey(String name, InputConstants.Type type, int keyCode, String category, CallbackInfo ci) {
        if (name != null && name.contains("playerex")) {
            if (ALL != null) {
                ALL.remove(name);
            }
        }
    }
}