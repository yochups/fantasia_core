package arcane_andre.fantasia_core.client.compat;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.forge.ForgeEmiStack;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.joefoxe.hexerei.block.ModBlocks;
import net.joefoxe.hexerei.data.recipes.DryingRackRecipe;
import net.joefoxe.hexerei.data.recipes.FluidMixingRecipe;
import net.joefoxe.hexerei.data.recipes.MixingCauldronRecipe;
import net.joefoxe.hexerei.data.recipes.MoonPhases;
import net.joefoxe.hexerei.fluid.PotionMixingRecipes;
import net.joefoxe.hexerei.util.HexereiTags;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.ModList;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@EmiEntrypoint
public class HexereiEmiPlugin implements EmiPlugin {

    private static final ResourceLocation ITEM_MIXING_TEXTURE = new ResourceLocation("hexerei", "textures/gui/mixing_cauldron_gui_jei.png");
    private static final ResourceLocation FLUID_MIXING_TEXTURE = new ResourceLocation("hexerei", "textures/gui/fluid_mixing_gui_jei.png");
    private static final ResourceLocation MOON_PHASES_TEXTURE = new ResourceLocation("hexerei", "textures/gui/moon_phases.png");
    private static final int[][] MIXING_POSITIONS = {{83, 18}, {105, 27}, {114, 49}, {105, 71}, {83, 80}, {61, 71}, {52, 49}, {61, 27}};

    private static final EmiRecipeCategory DRYING_RACK = new EmiRecipeCategory(
            new ResourceLocation("hexerei", "drying_rack"), EmiStack.of(ModBlocks.HERB_DRYING_RACK.get())) {
        @Override
        public Component getName() {
            return Component.translatable("block.hexerei.herb_drying_rack");
        }
    };

    private static final EmiRecipeCategory ITEM_MIXING = new EmiRecipeCategory(
            new ResourceLocation("hexerei", "mixingcauldron"), EmiStack.of(ModBlocks.MIXING_CAULDRON.get())) {
        @Override
        public Component getName() {
            return Component.literal("Item Mixing");
        }
    };

    private static final EmiRecipeCategory FLUID_MIXING = new EmiRecipeCategory(
            new ResourceLocation("hexerei", "fluid_mixing"), EmiStack.of(ModBlocks.MIXING_CAULDRON.get())) {
        @Override
        public Component getName() {
            return Component.translatable("gui.jei.category.fluid_mixing");
        }
    };

    private static final EmiRecipeCategory POTION_MIXING = new EmiRecipeCategory(
            new ResourceLocation("hexerei", "potion_mixing"), EmiStack.of(ModBlocks.MIXING_CAULDRON.get())) {
        @Override
        public Component getName() {
            return Component.translatable("gui.jei.category.potion_mixing");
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

        if (ModList.get().isLoaded("jei")) {
            return;
        }

        registry.addCategory(ITEM_MIXING);
        registry.addCategory(FLUID_MIXING);
        registry.addCategory(POTION_MIXING);
        registry.addWorkstation(ITEM_MIXING, EmiStack.of(ModBlocks.MIXING_CAULDRON.get()));
        registry.addWorkstation(FLUID_MIXING, EmiStack.of(ModBlocks.MIXING_CAULDRON.get()));
        registry.addWorkstation(POTION_MIXING, EmiStack.of(ModBlocks.MIXING_CAULDRON.get()));

        for (MixingCauldronRecipe recipe : registry.getRecipeManager().getAllRecipesFor(MixingCauldronRecipe.Type.INSTANCE)) {
            registry.addRecipe(new MixingRecipe(recipe));
        }

        for (FluidMixingRecipe recipe : registry.getRecipeManager().getAllRecipesFor(FluidMixingRecipe.Type.INSTANCE)) {
            registry.addRecipe(new FluidRecipe(recipe, false));
        }

        if (PotionMixingRecipes.ALL == null || PotionMixingRecipes.ALL.isEmpty()) {
            PotionMixingRecipes.ALL = PotionMixingRecipes.createRecipes();
        }
        for (FluidMixingRecipe recipe : PotionMixingRecipes.ALL) {
            registry.addRecipe(new FluidRecipe(recipe, true));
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

    private record MixingRecipe(MixingCauldronRecipe recipe) implements EmiRecipe {

        @Override
        public EmiRecipeCategory getCategory() {
            return ITEM_MIXING;
        }

        @Override
        public ResourceLocation getId() {
            return recipe.getId();
        }

        @Override
        public List<EmiIngredient> getInputs() {
            List<EmiIngredient> inputs = new ArrayList<>(recipe.getIngredients().stream().map(EmiIngredient::of).toList());
            FluidStack fluid = recipe.getLiquid().copy();
            if (!fluid.isEmpty()) {
                if (recipe.getFluidLevelsConsumed() != 0) {
                    fluid.setAmount(Math.max(0, Math.min(2000, recipe.getFluidLevelsConsumed())));
                }
                inputs.add(ForgeEmiStack.of(fluid));
            }
            return inputs;
        }

        @Override
        public List<EmiStack> getOutputs() {
            if (changesFluid(recipe.getLiquid(), recipe.getLiquidOutput())) {
                return List.of(EmiStack.of(recipe.getOutput()), ForgeEmiStack.of(recipe.getLiquidOutput()));
            }
            return List.of(EmiStack.of(recipe.getOutput()));
        }

        @Override
        public int getDisplayWidth() {
            return 186;
        }

        @Override
        public int getDisplayHeight() {
            return 109;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            boolean convertsFluid = changesFluid(recipe.getLiquid(), recipe.getLiquidOutput());
            addMixingFrame(widgets, ITEM_MIXING_TEXTURE, recipe.getOutput().getHoverName(), convertsFluid);
            FluidStack input = recipe.getLiquid().copy();
            if (recipe.getFluidLevelsConsumed() != 0) {
                input.setAmount(Math.max(0, Math.min(2000, recipe.getFluidLevelsConsumed())));
            }
            addMixingInputs(widgets, recipe.getIngredients().stream().map(EmiIngredient::of).toList(),
                    input, recipe.getHeatCondition(), recipe.getMoonCondition());
            widgets.addSlot(getOutputs().get(0), 156, convertsFluid ? 30 : 49).drawBack(false).recipeContext(this);
            if (convertsFluid) {
                widgets.addTexture(ITEM_MIXING_TEXTURE, 152, 71, 12, 10, 238, 50);
                widgets.addTank(getOutputs().get(1), 152, 71, 12, 10, 2000).drawBack(false);
            }
        }
    }

    private record FluidRecipe(FluidMixingRecipe recipe, boolean potion) implements EmiRecipe {

        @Override
        public EmiRecipeCategory getCategory() {
            return potion ? POTION_MIXING : FLUID_MIXING;
        }

        @Override
        public ResourceLocation getId() {
            return recipe.getId();
        }

        @Override
        public List<EmiIngredient> getInputs() {
            List<EmiIngredient> inputs = new ArrayList<>(recipe.getIngredients().stream().map(EmiIngredient::of).toList());
            if (!recipe.getLiquid().isEmpty()) {
                inputs.add(ForgeEmiStack.of(recipe.getLiquid()));
            }
            return inputs;
        }

        @Override
        public List<EmiStack> getOutputs() {
            return List.of(ForgeEmiStack.of(recipe.getLiquidOutput()));
        }

        @Override
        public int getDisplayWidth() {
            return 186;
        }

        @Override
        public int getDisplayHeight() {
            return 109;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            EmiStack output = getOutputs().get(0);
            addMixingFrame(widgets, FLUID_MIXING_TEXTURE, output.getName(),
                    changesFluid(recipe.getLiquid(), recipe.getLiquidOutput()));
            addMixingInputs(widgets, recipe.getIngredients().stream().map(EmiIngredient::of).toList(),
                    recipe.getLiquid(), recipe.getHeatCondition(), MoonPhases.MoonCondition.NONE);
            widgets.addTexture(FLUID_MIXING_TEXTURE, 152, 51, 12, 10, 238, 50);
            widgets.addTank(output, 152, 51, 12, 10, 2000).drawBack(false).recipeContext(this);
        }
    }

    private static boolean changesFluid(FluidStack input, FluidStack output) {
        return !output.isEmpty() && (!input.getFluid().isSame(output.getFluid()) || !Objects.equals(input.getTag(), output.getTag()));
    }

    private static void addMixingFrame(WidgetHolder widgets, ResourceLocation texture, Component name, boolean convertsFluid) {
        widgets.addTexture(texture, 0, 0, 186, 109, 0, 0);
        widgets.addTexture(texture, 138, 16, 47, 82, 209, convertsFluid ? 146 : 64);
        widgets.addText(name, 7, 4, 0x404040, false);
        if (convertsFluid) {
            widgets.addDrawable(139, 57, 47, 8, (graphics, x, y, delta) -> {
                graphics.pose().pushPose();
                graphics.pose().translate(x, y, 0);
                graphics.pose().scale(0.6F, 0.6F, 1.0F);
                graphics.drawString(Minecraft.getInstance().font,
                        Component.translatable("gui.jei.category.mixing_cauldron.convert_fluid"), 0, 0, 0x404040, false);
                graphics.pose().popPose();
            });
        }
    }

    private static void addMixingInputs(WidgetHolder widgets, List<EmiIngredient> ingredients, FluidStack fluid,
                                        FluidMixingRecipe.HeatCondition heat, MoonPhases.MoonCondition moon) {
        if (!fluid.isEmpty()) {
            widgets.addTank(ForgeEmiStack.of(fluid), 20, 57, 16, 32, 2000).drawBack(false);
        }
        if (heat != FluidMixingRecipe.HeatCondition.NONE) {
            widgets.addSlot(EmiIngredient.of(HexereiTags.Blocks.HEAT_SOURCES), 80, 72).drawBack(false)
                    .appendTooltip(Component.translatable("tooltip.hexerei.heat_source"));
        }

        ItemStack cauldron = new ItemStack(ModBlocks.MIXING_CAULDRON.get());
        widgets.addDrawable(59, 31, 58, 55, (graphics, x, y, delta) -> {
            graphics.pose().pushPose();
            graphics.pose().translate(x + 5, y + 2, 50);
            graphics.pose().scale(3.0F, 3.0F, 3.0F);
            graphics.renderItem(cauldron, 0, 0);
            graphics.pose().popPose();
        });

        for (int i = 0; i < ingredients.size() && i < MIXING_POSITIONS.length; ++i) {
            widgets.addSlot(ingredients.get(i), MIXING_POSITIONS[i][0], MIXING_POSITIONS[i][1]).drawBack(false);
        }
        if (moon != MoonPhases.MoonCondition.NONE) {
            int index = switch (moon) {
                case FULL_MOON -> 0;
                case WANING_GIBBOUS -> 1;
                case LAST_QUARTER -> 2;
                case WANING_CRESCENT -> 3;
                case NEW_MOON -> 4;
                case WAXING_CRESCENT -> 5;
                case FIRST_QUARTER -> 6;
                case WAXING_GIBBOUS -> 7;
                default -> 0;
            };
            widgets.addTexture(MOON_PHASES_TEXTURE, 84, 38, 8, 8, 12 + index % 4 * 32, 12 + index / 4 * 32);
            widgets.addTooltipText(List.of(Component.translatable(moon.getNameTranslated())), 80, 35, 16, 16);
        }
    }
}
