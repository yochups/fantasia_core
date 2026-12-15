package arcane_andre.fantasia_core.mixin.client;

import arcane_andre.fantasia_core.client.CombatRollInput;
import net.combatroll.client.Keybindings;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public class CombatRollKeyMappingMixin {

    @Inject(method = "setDown", at = @At("HEAD"))
    private void fantasia$trackRollRelease(boolean down, CallbackInfo ci) {
        if ((Object) this == Keybindings.roll) {
            CombatRollInput.setDown(down);
        }
    }

    @Inject(method = "isDown", at = @At("HEAD"), cancellable = true)
    private void fantasia$useClickInput(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this == Keybindings.roll) {
            cir.setReturnValue(false);
        }
    }
}
