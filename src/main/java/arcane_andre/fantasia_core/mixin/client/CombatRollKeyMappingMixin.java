package arcane_andre.fantasia_core.mixin.client;

import arcane_andre.fantasia_core.client.CombatRollInput;
import net.combatroll.client.Keybindings;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyMapping.class)
public class CombatRollKeyMappingMixin {

    @Inject(method = "setDown", at = @At("HEAD"))
    private void fantasia$trackRollRelease(boolean down, CallbackInfo ci) {
        if (!down && (Object) this == Keybindings.roll) {
            CombatRollInput.setReleased(true);
        }
    }
}
