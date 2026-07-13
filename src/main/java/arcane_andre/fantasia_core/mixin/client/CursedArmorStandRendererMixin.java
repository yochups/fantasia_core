package arcane_andre.fantasia_core.mixin.client;

import arcane_andre.fantasia_core.client.layer.ArmorDecorationGeoLayer;
import io.redspace.ironsspellbooks.entity.mobs.wizards.cursed_armor_stand.CursedArmorStandRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CursedArmorStandRenderer.class)
public class CursedArmorStandRendererMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void fantasia$addLayer(EntityRendererProvider.Context ctx, CallbackInfo ci) {

        CursedArmorStandRenderer self = (CursedArmorStandRenderer)(Object)this;

        self.addRenderLayer(
                new ArmorDecorationGeoLayer<>(self)
        );
    }
}