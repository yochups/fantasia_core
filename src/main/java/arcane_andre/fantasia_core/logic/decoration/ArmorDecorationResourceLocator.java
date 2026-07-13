package arcane_andre.fantasia_core.logic.decoration;

import com.magistuarmory.client.render.model.ModModels;
import com.magistuarmory.item.ArmorDecorationItem;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

public class ArmorDecorationResourceLocator {

    public static ModelLayerLocation getLayerLocation(ArmorDecorationItem.DecorationInfo info) {
        return ModModels.createDecorationLocation(info.location());
    }
    public static ResourceLocation getTexture(ArmorDecorationItem.DecorationInfo info, boolean overlay) {
        return ResourceLocation.fromNamespaceAndPath(
                info.location().getNamespace(),
                "textures/models/armor/" + info.location().getPath() + (overlay ? "_overlay.png" : ".png")
        );
    }
}