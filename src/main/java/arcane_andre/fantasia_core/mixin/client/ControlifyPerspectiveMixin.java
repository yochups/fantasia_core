package arcane_andre.fantasia_core.mixin.client;

import com.github.exopandora.shouldersurfing.api.client.IShoulderSurfing;
import net.minecraft.client.CameraType;
import net.minecraft.client.Options;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "dev.isxander.controlify.ingame.InGameInputHandler", remap = false)
public class ControlifyPerspectiveMixin {

    @Redirect(method = "handleKeybinds", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Options;m_92157_(Lnet/minecraft/client/CameraType;)V", remap = false),
            remap = false)
    private void fantasia$shoulderPerspective(Options options, CameraType type) {
        if (ModList.get().isLoaded("shouldersurfing")) {
            IShoulderSurfing.getInstance().togglePerspective();
        } else {
            options.setCameraType(type);
        }
    }
}
