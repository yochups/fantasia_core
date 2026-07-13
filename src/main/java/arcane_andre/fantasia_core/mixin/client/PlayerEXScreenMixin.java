package arcane_andre.fantasia_core.mixin.client;

import arcane_andre.fantasia_core.FantasiaCore;
import com.bibireden.playerex.ui.PlayerEXScreen;
import io.wispforest.owo.ui.container.FlowLayout;
import io.wispforest.owo.ui.core.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = PlayerEXScreen.class, remap = false)
public class PlayerEXScreenMixin {

    @Inject(method = "build", at = @At("TAIL"), remap = false)
    private void removeCollapseButton(FlowLayout rootComponent, CallbackInfo ci) {
        try {
            FlowLayout listLayout = rootComponent.childById(FlowLayout.class, "list");
            if (listLayout == null) return;

            List<Component> toRemove = new ArrayList<>();

            for (Component child : listLayout.children()) {
                String className = child.getClass().getSimpleName();
                if (className.contains("ButtonComponent") || className.equals("Button")) {
                    toRemove.add(child);
                }
            }

            for (Component button : toRemove) {
                listLayout.removeChild(button);
            }
        } catch (Exception e) {
            FantasiaCore.LOGGER.error("[Fantasia] Error while attempting to remove the collapse button: " + e.getMessage());
        }
    }
}