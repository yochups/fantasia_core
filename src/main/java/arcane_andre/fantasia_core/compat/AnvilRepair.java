package arcane_andre.fantasia_core.compat;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AnvilRepair {

    private static final Map<Key, Integer> RECIPES = new ConcurrentHashMap<>();

    public static void add(String item, String material, int durability) {
        ResourceLocation itemId = ResourceLocation.tryParse(item);
        ResourceLocation materialId = ResourceLocation.tryParse(material);
        if (itemId == null || materialId == null || durability <= 0) {
            throw new IllegalArgumentException("Invalid anvil repair recipe");
        }
        RECIPES.put(new Key(itemId, materialId), durability);
    }

    public static void remove(String item, String material) {
        ResourceLocation itemId = ResourceLocation.tryParse(item);
        ResourceLocation materialId = ResourceLocation.tryParse(material);
        if (itemId != null && materialId != null) {
            RECIPES.remove(new Key(itemId, materialId));
        }
    }

    public static void clear() {
        RECIPES.clear();
    }

    public static int get(ResourceLocation item, ResourceLocation material) {
        return RECIPES.getOrDefault(new Key(item, material), 0);
    }

    private record Key(ResourceLocation item, ResourceLocation material) {
    }
}
