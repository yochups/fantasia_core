package arcane_andre.fantasia_core.mixin.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.controls.KeyBindsScreen;
import org.apache.commons.lang3.ArrayUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyBindsScreen.class)
public class KeyBindsScreenMixin {

    // Alterado para @At("RETURN") para permitir a injeção segura após a inicialização da tela
    @Inject(method = "<init>", at = @At("RETURN"))
    private void fantasia$removePlayerEXBeforeScreenInits(CallbackInfo ci) {
        KeyMapping[] currentMappings = Minecraft.getInstance().options.keyMappings;
        if (currentMappings == null) return;

        // Varre e limpa o array global de opções
        for (int i = 0; i < currentMappings.length; i++) {
            if (currentMappings[i] != null && currentMappings[i].getName() != null) {
                if (currentMappings[i].getName().contains("playerex")) {
                    currentMappings = ArrayUtils.remove(currentMappings, i);
                    i--;
                }
            }
        }

        // Aplica o array filtrado de volta nas opções do Minecraft
        Minecraft.getInstance().options.keyMappings = currentMappings;
    }
}