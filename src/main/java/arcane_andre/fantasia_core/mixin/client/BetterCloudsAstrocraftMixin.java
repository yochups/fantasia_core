package arcane_andre.fantasia_core.mixin.client;

import arcane_andre.fantasia_core.client.compat.AstrocraftClouds;
import com.qendolin.betterclouds.clouds.shaders.Uniform;
import net.minecraftforge.fml.ModList;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.qendolin.betterclouds.clouds.shaders.Uniform$Cached", remap = false)
public class BetterCloudsAstrocraftMixin {

    @Unique
    private boolean fantasia$updating;

    @Inject(method = "setVec4(FFFF)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void fantasia$alignHalo(float x, float y, float z, float time, CallbackInfo ci) {
        if (fantasia$updating || !ModList.get().isLoaded("astrocraft")
                || !"u_sun_direction".equals(((BetterCloudsUniformAccessor) this).fantasia$getName())) {
            return;
        }
        AstrocraftClouds.Halo halo = AstrocraftClouds.halo();
        if (halo == null) {
            return;
        }
        Vector3f direction = halo.direction();
        fantasia$updating = true;
        try {
            ((Uniform) (Object) this).setVec4(direction.x, direction.y, direction.z, time);
        } finally {
            fantasia$updating = false;
        }
        ci.cancel();
    }

    @Inject(method = "setVec3(FFF)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void fantasia$alignHaloAxis(float x, float y, float z, CallbackInfo ci) {
        if (fantasia$updating || !ModList.get().isLoaded("astrocraft")
                || !"u_sun_axis".equals(((BetterCloudsUniformAccessor) this).fantasia$getName())) {
            return;
        }
        AstrocraftClouds.Halo halo = AstrocraftClouds.halo();
        if (halo == null) {
            return;
        }
        Vector3f axis = halo.axis();
        fantasia$updating = true;
        try {
            ((Uniform) (Object) this).setVec3(axis.x, axis.y, axis.z);
        } finally {
            fantasia$updating = false;
        }
        ci.cancel();
    }
}
