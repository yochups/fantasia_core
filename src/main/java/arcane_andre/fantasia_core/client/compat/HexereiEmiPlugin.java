package arcane_andre.fantasia_core.client.compat;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.forge.ForgeEmiStack;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.joefoxe.hexerei.block.ModBlocks;
import net.joefoxe.hexerei.data.recipes.DryingRackRecipe;
import net.joefoxe.hexerei.data.recipes.FluidMixingRecipe;
import net.joefoxe.hexerei.data.recipes.MixingCauldronRecipe;
import net.joefoxe.hexerei.data.recipes.MoonPhases;
import net.joefoxe.hexerei.data.recipes.PestleAndMortarRecipe;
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
    private static final ResourceLocation PESTLE_AND_MORTAR_TEXTURE = new ResourceLocation("hexerei", "textures/gui/pestle_and_mortar_jei.png");
    private static final ResourceLocation DRYING_RACK_TEXTURE = new ResourceLocation("hexerei", "textures/gui/drying_rack_jei.png");
    private static final int[][] MIXING_POSITIONS = {{83, 18}, {105, 27}, {114, 49}, {105, 71}, {83, 80}, {61, 71}, {52, 49}, {61, 27}};
    private static final int[][] GRINDING_POSITIONS = {{11, 14}, {20, 36}, {42, 45}, {64, 36}, {73, 14}};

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

    private static final EmiRecipeCategory PESTLE_AND_MORTAR = new EmiRecipeCategory(
            new ResourceLocation("hexerei", "pestle_and_mortar"), EmiStack.of(ModBlocks.PESTLE_AND_MORTAR.get())) {
        @Override
        public Component getName() {
            return Component.translatable("block.hexerei.pestle_and_mortar");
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
        registry.addCategory(PESTLE_AND_MORTAR);
        registry.addWorkstation(ITEM_MIXING, EmiStack.of(ModBlocks.MIXING_CAULDRON.get()));
        registry.addWorkstation(FLUID_MIXING, EmiStack.of(ModBlocks.MIXING_CAULDRON.get()));
        registry.addWorkstation(POTION_MIXING, EmiStack.of(ModBlocks.MIXING_CAULDRON.get()));
        registry.addWorkstation(PESTLE_AND_MORTAR, EmiStack.of(ModBlocks.PESTLE_AND_MORTAR.get()));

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

        for (PestleAndMortarRecipe recipe : registry.getRecipeManager().getAllRecipesFor(PestleAndMortarRecipe.Type.INSTANCE)) {
            registry.addRecipe(new GrindingRecipe(recipe));
        }

        HexereiEmiRecipes.register(registry);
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
            return 100;
        }

        @Override
        public int getDisplayHeight() {
            return 53;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addTexture(DRYING_RACK_TEXTURE, 0, 0, 100, 53, 0, 0);
            widgets.addSlot(getInputs().get(0), 14, 16).drawBack(false);
            widgets.addSlot(getOutputs().get(0), 70, 16).drawBack(false).recipeContext(this);
            int dryingTime = recipe.getDryingTime();
            String seconds = dryingTime % 20 == 0 ? Integer.toString(dryingTime / 20)
                    : Float.toString(dryingTime / 20.0F);
            widgets.addDrawable(0, 0, 100, 53, (graphics, x, y, delta) -> {
                graphics.pose().pushPose();
                graphics.pose().translate(x, y, 0);
                graphics.pose().scale(0.6F, 0.6F, 1.0F);
                graphics.drawString(Minecraft.getInstance().font, recipe.getOutput().getHoverName(),
                        8, 7, 0x404040, false);
                graphics.drawString(Minecraft.getInstance().font,
                        Component.translatable("gui.jei.category.dipper.dry_time_1"), 10, 68, 0x808080, false);
                graphics.drawString(Minecraft.getInstance().font,
                        Component.translatable("gui.jei.category.dipper.resultSeconds", seconds),
                        92, 68, 0x808080, false);
                graphics.pose().popPose();
            });
        }
    }

    private record GrindingRecipe(PestleAndMortarRecipe recipe) implements EmiRecipe {

        @Override
        public EmiRecipeCategory getCategory() {
            return PESTLE_AND_MORTAR;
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
            return 143;
        }

        @Override
        public int getDisplayHeight() {
            return 80;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            int grindingTime = recipe.getGrindingTime();
            String seconds = grindingTime % 20 == 0 ? Integer.toString(grindingTime / 20)
                    : Float.toString(grindingTime / 20.0F);
            widgets.addTexture(PESTLE_AND_MORTAR_TEXTURE, 0, 0, 143, 80, 0, 0);
            List<EmiIngredient> inputs = getInputs();
            for (int i = 0; i < inputs.size() && i < GRINDING_POSITIONS.length; ++i) {
                widgets.addSlot(inputs.get(i), GRINDING_POSITIONS[i][0], GRINDING_POSITIONS[i][1]).drawBack(false);
            }
            widgets.addSlot(getOutputs().get(0), 117, 31).drawBack(false).recipeContext(this);
            widgets.addDrawable(0, 0, 143, 80, (graphics, x, y, delta) -> {
                graphics.pose().pushPose();
                graphics.pose().translate(x, y, 0);
                graphics.pose().scale(0.6F, 0.6F, 1.0F);
                graphics.drawString(Minecraft.getInstance().font, recipe.getOutput().getHoverName(),
                        8, 7, 0x404040, false);
                graphics.drawString(Minecraft.getInstance().font,
                        Component.translatable("gui.jei.category.pestle_and_mortar.grind_time_1"),
                        10, 114, 0x808080, false);
                graphics.drawString(Minecraft.getInstance().font,
                        Component.translatable("gui.jei.category.dipper.resultSeconds", seconds),
                        97, 114, 0x808080, false);
                graphics.pose().popPose();
            });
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
