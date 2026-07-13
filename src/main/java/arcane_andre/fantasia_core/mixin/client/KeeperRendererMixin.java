package arcane_andre.fantasia_core.mixin.client;

import arcane_andre.fantasia_core.client.layer.ArmorDecorationGeoLayer;
import io.redspace.ironsspellbooks.entity.mobs.keeper.KeeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

@Mixin(KeeperRenderer.class)
public class KeeperRendererMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void fantasia$addLayer(EntityRendererProvider.Context ctx, CallbackInfo ci) {

        KeeperRenderer self = (KeeperRenderer)(Object)this;

        self.addRenderLayer(
                new ArmorDecorationGeoLayer<>(self)
        );
    }
}