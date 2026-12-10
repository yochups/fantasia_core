package arcane_andre.fantasia_core.client.compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import net.joefoxe.hexerei.block.ModBlocks;
import net.joefoxe.hexerei.data.recipes.DryingRackRecipe;
import net.joefoxe.hexerei.integration.jei.DryingRackRecipeCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

@JeiPlugin
public class HexereiDryingRackJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation("fantasia_core", "hexerei_drying_racks");
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        RecipeType<DryingRackRecipe> type = new RecipeType<>(DryingRackRecipeCategory.UID, DryingRackRecipe.class);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.WILLOW_DRYING_RACK.get()), type);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.MAHOGANY_DRYING_RACK.get()), type);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.WITCH_HAZEL_DRYING_RACK.get()), type);
    }
}
