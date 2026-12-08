package arcane_andre.fantasia_core.client.compat;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.joefoxe.hexerei.block.ModBlocks;
import net.joefoxe.hexerei.data.recipes.DryingRackRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

@EmiEntrypoint
public class HexereiEmiPlugin implements EmiPlugin {

    private static final EmiRecipeCategory DRYING_RACK = new EmiRecipeCategory(
            new ResourceLocation("hexerei", "drying_rack"), EmiStack.of(ModBlocks.HERB_DRYING_RACK.get())) {
        @Override
        public Component getName() {
            return Component.translatable("block.hexerei.herb_drying_rack");
        }
    };

    @Override
    public void register(EmiRegistry registry) {
        registry.addCategory(DRYING_RACK);
        registry.addWorkstation(DRYING_RACK, EmiStack.of(ModBlocks.HERB_DRYING_RACK.get()));
        registry.addWorkstation(DRYING_RACK, EmiStack.of(ModBlocks.WILLOW_DRYING_RACK.get()));
        registry.addWorkstation(DRYING_RACK, EmiStack.of(ModBlocks.MAHOGANY_DRYING_RACK.get()));
        registry.addWorkstation(DRYING_RACK, EmiStack.of(ModBlocks.WITCH_HAZEL_DRYING_RACK.get()));

        for (DryingRackRecipe recipe : registry.getRecipeManager().getAllRecipesFor(DryingRackRecipe.Type.INSTANCE)) {
            registry.addRecipe(new DryingRecipe(recipe));
        }
    }

    private record DryingRecipe(DryingRackRecipe recipe) implements EmiRecipe {

        @Override
        public EmiRecipeCategory getCategory() {
            return DRYING_RACK;
        }

        @Override
        public ResourceLocation getId() {
            return recipe.getId();
        }

        @Override
        public List<EmiIngredient> getInputs() {
            return recipe.getIngredients().stream().map(EmiIngredient::of).toList();
        }

        @Override
        public List<EmiStack> getOutputs() {
            return List.of(EmiStack.of(recipe.getOutput()));
        }

        @Override
        public int getDisplayWidth() {
            return 80;
        }

        @Override
        public int getDisplayHeight() {
            return 36;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            List<EmiIngredient> inputs = getInputs();
            for (int i = 0; i < inputs.size(); ++i) {
                widgets.addSlot(inputs.get(i), i * 18, 3);
            }
            widgets.addTexture(EmiTexture.EMPTY_ARROW, 25, 4);
            widgets.addSlot(getOutputs().get(0), 59, 3).recipeContext(this);
            widgets.addText(Component.literal(recipe.getDryingTime() / 20 + "s"), 40, 25, 0x777777, true);
        }
    }
}
