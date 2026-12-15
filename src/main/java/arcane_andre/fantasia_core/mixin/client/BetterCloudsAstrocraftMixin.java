package arcane_andre.fantasia_core.mixin.client;

import arcane_andre.fantasia_core.client.compat.AstrocraftClouds;
import com.qendolin.betterclouds.clouds.shaders.Uniform;
import net.minecraftforge.fml.ModList;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.qendolin.betterclouds.clouds.Renderer", remap = false)
public class BetterCloudsAstrocraftMixin {

    private Vector3f fantasia$haloAxis;

    @Redirect(method = "render", at = @At(value = "INVOKE",
            target = "Lcom/qendolin/betterclouds/clouds/shaders/Uniform;setVec4(FFFF)V", ordinal = 1))
    private void fantasia$alignHalo(Uniform uniform, float x, float y, float z, float time) {
        if (ModList.get().isLoaded("astrocraft")) {
            AstrocraftClouds.Halo halo = AstrocraftClouds.halo();
            if (halo != null) {
                Vector3f direction = halo.direction();
                fantasia$haloAxis = halo.axis();
                uniform.setVec4(direction.x, direction.y, direction.z, time);
                return;
            }
        }
        fantasia$haloAxis = null;
        uniform.setVec4(x, y, z, time);
    }

    @Redirect(method = "render", at = @At(value = "INVOKE",
            target = "Lcom/qendolin/betterclouds/clouds/shaders/Uniform;setVec3(FFF)V", ordinal = 2))
    private void fantasia$alignHaloAxis(Uniform uniform, float x, float y, float z) {
        if (fantasia$haloAxis != null) {
            uniform.setVec3(fantasia$haloAxis.x, fantasia$haloAxis.y, fantasia$haloAxis.z);
        } else {
            uniform.setVec3(x, y, z);
        }
    }
}
