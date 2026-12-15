package arcane_andre.fantasia_core.event;

import arcane_andre.fantasia_core.FantasiaCore;
import arcane_andre.fantasia_core.compat.AnvilRepair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = FantasiaCore.MOD_ID)
public class AnvilRepairEvents {

    @SubscribeEvent
    public static void repair(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        if (!left.isDamageableItem() || !left.isDamaged() || right.isEmpty()) {
            return;
        }
        ResourceLocation item = ForgeRegistries.ITEMS.getKey(left.getItem());
        ResourceLocation material = ForgeRegistries.ITEMS.getKey(right.getItem());
        if (item == null || material == null) {
            return;
        }
        int restore = AnvilRepair.get(item, material);
        if (restore <= 0) {
            return;
        }
        int materials = Math.min(right.getCount(), (left.getDamageValue() + restore - 1) / restore);
        ItemStack output = left.copy();
        output.setDamageValue(Math.max(0, left.getDamageValue() - restore * materials));
        event.setOutput(output);
        event.setMaterialCost(materials);
        event.setCost(Math.max(1, materials));
    }
}
