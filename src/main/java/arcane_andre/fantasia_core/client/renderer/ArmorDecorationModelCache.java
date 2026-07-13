package arcane_andre.fantasia_core.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import java.util.HashMap;
import java.util.Map;

public class ArmorDecorationModelCache {

    private static final Map<ModelLayerLocation, ModelPart> CACHE = new HashMap<>();

    public static ModelPart getModel(ModelLayerLocation layer) {
        if (layer == null) return null;

        return CACHE.computeIfAbsent(layer, l -> {
            try {
                return Minecraft.getInstance().getEntityModels().bakeLayer(l);
            } catch (Exception e) {
                return null;
            }
        });
    }

    public static void clearCache() {
        CACHE.clear();
    }
}