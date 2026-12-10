package arcane_andre.fantasia_core.client.compat;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.forge.ForgeEmiStack;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiRenderable;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.joefoxe.hexerei.Hexerei;
import net.joefoxe.hexerei.block.ModBlocks;
import net.joefoxe.hexerei.block.custom.MixingCauldron;
import net.joefoxe.hexerei.data.recipes.DryingRackRecipe;
import net.joefoxe.hexerei.data.recipes.FluidMixingRecipe;
import net.joefoxe.hexerei.data.recipes.MixingCauldronRecipe;
import net.joefoxe.hexerei.data.recipes.MoonPhases;
import net.joefoxe.hexerei.data.recipes.PestleAndMortarRecipe;
import net.joefoxe.hexerei.fluid.PotionMixingRecipes;
import net.joefoxe.hexerei.util.HexereiTags;
import net.joefoxe.hexerei.tileentity.renderer.MixingCauldronRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.common.Tags;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Matrix4f;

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
            new ResourceLocation("hexerei", "mixingcauldron"), mixingIcon(0)) {
        @Override
        public Component getName() {
            return Component.literal("Item Mixing");
        }
    };

    private static final EmiRecipeCategory FLUID_MIXING = new EmiRecipeCategory(
            new ResourceLocation("hexerei", "fluid_mixing"), mixingIcon(1)) {
        @Override
        public Component getName() {
            return Component.translatable("gui.jei.category.fluid_mixing");
        }
    };

    private static final EmiRecipeCategory POTION_MIXING = new EmiRecipeCategory(
            new ResourceLocation("hexerei", "potion_mixing"), mixingIcon(2)) {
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
            widgets.addDrawable(0, 0, 100, 53, (graphics, mouseX, mouseY, delta) -> {
                graphics.pose().pushPose();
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
            widgets.addDrawable(0, 0, 143, 80, (graphics, mouseX, mouseY, delta) -> {
                graphics.pose().pushPose();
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
            addMixingInputs(widgets, recipe.getIngredients(), input, recipe.getLiquidOutput(), recipe.getOutput(),
                    recipe.getFluidLevelsConsumed(), recipe.getHeatCondition(), recipe.getMoonCondition());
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
            addMixingInputs(widgets, recipe.getIngredients(), recipe.getLiquid(), recipe.getLiquidOutput(), ItemStack.EMPTY,
                    0, recipe.getHeatCondition(), MoonPhases.MoonCondition.NONE);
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
            widgets.addDrawable(139, 57, 47, 8, (graphics, mouseX, mouseY, delta) -> {
                graphics.pose().pushPose();
                graphics.pose().scale(0.6F, 0.6F, 1.0F);
                graphics.drawString(Minecraft.getInstance().font,
                        Component.translatable("gui.jei.category.mixing_cauldron.convert_fluid"), 0, 0, 0x404040, false);
                graphics.pose().popPose();
            });
        }
    }

    private static void addMixingInputs(WidgetHolder widgets, List<Ingredient> ingredients, FluidStack fluid, FluidStack outputFluid,
                                        ItemStack outputItem, int fluidConsumed, FluidMixingRecipe.HeatCondition heat,
                                        MoonPhases.MoonCondition moon) {
        if (!fluid.isEmpty()) {
            widgets.addTank(ForgeEmiStack.of(fluid), 20, 57, 16, 32, 2000).drawBack(false);
        }
        Block heatSource = Blocks.AIR;
        if (ForgeRegistries.BLOCKS.tags() != null) {
            heatSource = ForgeRegistries.BLOCKS.tags().getTag(HexereiTags.Blocks.HEAT_SOURCES)
                    .getRandomElement(RandomSource.create()).orElse(Blocks.AIR);
        }
        Block finalHeatSource = heatSource;
        widgets.addDrawable(0, 0, 186, 109, (graphics, mouseX, mouseY, delta) ->
                renderMixingCauldron(graphics, ingredients, fluid, outputFluid, outputItem, fluidConsumed,
                        heat, moon, finalHeatSource));
        if (heat != FluidMixingRecipe.HeatCondition.NONE) {
            widgets.addTooltipText(List.of(Component.translatable("tooltip.hexerei.heat_source")), 79, 59, 24, 18);
        }

        for (int i = 0; i < ingredients.size() && i < MIXING_POSITIONS.length; ++i) {
            widgets.addSlot(EmiIngredient.of(ingredients.get(i)), MIXING_POSITIONS[i][0], MIXING_POSITIONS[i][1]).drawBack(false);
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

    private static void renderMixingCauldron(GuiGraphics graphics, List<Ingredient> ingredients, FluidStack input,
                                             FluidStack output, ItemStack outputItem, int fluidConsumed,
                                             FluidMixingRecipe.HeatCondition heat, MoonPhases.MoonCondition moon,
                                             Block heatSource) {
        Minecraft minecraft = Minecraft.getInstance();
        boolean heated = heat != FluidMixingRecipe.HeatCondition.NONE;
        float wholeScale = moon == MoonPhases.MoonCondition.NONE ? 1.0F : 0.75F;
        BlockState cauldron = ModBlocks.MIXING_CAULDRON.get().defaultBlockState().setValue(MixingCauldron.GUI_RENDER, true);
        PoseStack pose = graphics.pose();
        RenderSystem.enableDepthTest();
        RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
        RenderSystem.enableBlend();
        pose.pushPose();
        pose.translate(heated ? 75.0F : 70.0F, heated ? 67.0F : 73.0F, 100.0F);
        pose.translate(8.0F / wholeScale, -8.0F / wholeScale, 0.0F);
        if (wholeScale != 1.0F) {
            pose.translate(0.0F, 4.0F / wholeScale, 0.0F);
        }
        float scale = (heated ? 16.0F : 20.0F) * wholeScale;
        pose.scale(scale, scale, scale);
        pose.mulPoseMatrix(new Matrix4f().scale(1, -1, 1));
        if (heated) {
            pose.translate(0.5F, 0.0F, 0.5F);
        }
        pose.mulPose(Axis.XP.rotationDegrees(20.0F));
        pose.mulPose(Axis.YP.rotationDegrees(30.0F));
        if (heated) {
            pose.translate(-0.5F, 0.0F, -0.5F);
        }

        MultiBufferSource.BufferSource buffer = minecraft.renderBuffers().bufferSource();
        Lighting.setupFor3DItems();
        if (heated) {
            pose.last().normal().rotate(Axis.YP.rotationDegrees(-45.0F));
        }
        renderMixingBlock(pose, buffer, cauldron, heated ? 0xFFFFFFFF : 0xFF404040);
        if (heated && heatSource != Blocks.AIR) {
            pose.pushPose();
            pose.translate(0.0F, -1.0F, 0.0F);
            BlockState source = heatSource.defaultBlockState();
            if (heatSource instanceof LiquidBlock liquid) {
                MixingCauldronRenderer.renderFluidBlockGUI(pose, buffer,
                        new FluidStack(liquid.getFluid(), 2000), 1.0F, OverlayTexture.NO_OVERLAY);
            }
            renderMixingBlock(pose, buffer, source, 0xFFFFFFFF);
            pose.popPose();
        }

        float ticks = Hexerei.getClientTicks();
        float craftPercent = ticks % 100 / 100.0F;
        boolean showOutput = ticks % 200 >= 100;
        FluidStack shown = showOutput && !output.isEmpty() ? output : input;
        float fill = showOutput ? 1.0F - Math.min(1.0F, fluidConsumed / 2000.0F) * craftPercent : 1.0F;
        if (!shown.isEmpty()) {
            if (shown.getFluid().is(Tags.Fluids.GASEOUS)) {
                MixingCauldronRenderer.renderFluidGUI(pose, buffer, shown, fill, 1.0F, OverlayTexture.NO_OVERLAY);
            } else {
                MixingCauldronRenderer.renderFluidGUI(pose, buffer, shown, 1.0F, fill, OverlayTexture.NO_OVERLAY);
            }
        }
        if (minecraft.level != null) {
            float height = MixingCauldronRenderer.MIN_Y + (MixingCauldronRenderer.MAX_Y - MixingCauldronRenderer.MIN_Y) * fill;
            if (showOutput && !outputItem.isEmpty()) {
                pose.pushPose();
                pose.translate(0.5F, height + 1.0F / 256.0F, 0.5F);
                pose.mulPose(Axis.YP.rotationDegrees(45.0F - (1.0F - craftPercent) * (1.0F - craftPercent) * 720.0F));
                pose.mulPose(Axis.XP.rotationDegrees(85.0F));
                pose.scale(0.4F, 0.4F, 0.4F);
                minecraft.getItemRenderer().renderStatic(outputItem, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY, pose, buffer, minecraft.level, 1);
                pose.popPose();
            } else if (!showOutput) {
                for (int i = 0; i < ingredients.size(); ++i) {
                    ItemStack[] items = ingredients.get(i).getItems();
                    if (items.length == 0) {
                        continue;
                    }
                    ItemStack item = items[(int) (Hexerei.getClientTicksWithoutPartial() / 40) % items.length];
                    if (item.isEmpty()) {
                        continue;
                    }
                    pose.pushPose();
                    pose.translate(0.5F, height + 1.0F / 256.0F, 0.5F);
                    double rotation = 0.8D * i + craftPercent * 20.0F * craftPercent;
                    pose.translate(Math.sin(rotation) / (3.5F + craftPercent * craftPercent * 10.0F),
                            Math.sin(Math.PI * ticks / 30.0D + i * 20.0D) * 0.02D,
                            Math.cos(rotation) / (3.5F + craftPercent * craftPercent * 10.0F));
                    pose.mulPose(Axis.YP.rotationDegrees(45.0F * i - 1.0F));
                    pose.mulPose(Axis.XP.rotationDegrees(82.5F));
                    pose.scale(0.4F * (1.0F - craftPercent * 0.5F),
                            0.4F * (1.0F - craftPercent * 0.5F), 0.4F * (1.0F - craftPercent * 0.5F));
                    minecraft.getItemRenderer().renderStatic(item, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT,
                            OverlayTexture.NO_OVERLAY, pose, buffer, minecraft.level, 1);
                    pose.popPose();
                }
            }
        }
        pose.popPose();
        Lighting.setupFor3DItems();
        buffer.endBatch();
        RenderSystem.enableDepthTest();
    }

    private static void renderMixingBlock(PoseStack pose, MultiBufferSource buffer, BlockState state, int color) {
        if (state.getRenderShape() == RenderShape.MODEL) {
            BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
            float red = (color >> 16 & 255) / 255.0F;
            float green = (color >> 8 & 255) / 255.0F;
            float blue = (color & 255) / 255.0F;
            dispatcher.getModelRenderer().renderModel(pose.last(), buffer.getBuffer(ItemBlockRenderTypes.getRenderType(state, false)),
                    state, dispatcher.getBlockModel(state), red, green, blue, LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        } else if (state.getRenderShape() == RenderShape.ENTITYBLOCK_ANIMATED) {
            ItemStack stack = new ItemStack(state.getBlock());
            pose.translate(0.2F, -0.1F, -0.1F);
            IClientItemExtensions.of(stack.getItem()).getCustomRenderer().renderByItem(stack,
                    net.minecraft.world.item.ItemDisplayContext.NONE, pose, buffer, LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY);
        }
    }

    private static EmiRenderable mixingIcon(int type) {
        return (graphics, x, y, delta) -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level == null) {
                graphics.renderItem(new ItemStack(ModBlocks.MIXING_CAULDRON.get()), x, y);
                return;
            }
            FluidStack fluid = FluidStack.EMPTY;
            ItemStack overlay = type == 1 ? new ItemStack(Items.WATER_BUCKET) : new ItemStack(Items.POTION);
            if (type == 0) {
                List<MixingCauldronRecipe> recipes = minecraft.level.getRecipeManager()
                        .getAllRecipesFor(MixingCauldronRecipe.Type.INSTANCE);
                if (!recipes.isEmpty()) {
                    MixingCauldronRecipe recipe = recipes.get((int) (Hexerei.getClientTicks() / 200) % recipes.size());
                    fluid = recipe.getLiquid();
                    overlay = recipe.getOutput();
                }
            } else {
                List<FluidMixingRecipe> recipes = type == 1 ? minecraft.level.getRecipeManager()
                        .getAllRecipesFor(FluidMixingRecipe.Type.INSTANCE) : PotionMixingRecipes.ALL;
                if (recipes != null && !recipes.isEmpty()) {
                    fluid = recipes.get((int) (Hexerei.getClientTicks() / 200) % recipes.size()).getLiquid();
                }
            }

            PoseStack pose = graphics.pose();
            MultiBufferSource.BufferSource buffer = minecraft.renderBuffers().bufferSource();
            pose.pushPose();
            pose.translate(x, y, 0);
            pose.mulPoseMatrix(new Matrix4f().scale(1, -1, 1));
            pose.translate(2.0F, -13.0F, 0.0F);
            pose.scale(10.0F, 10.0F, 10.0F);
            pose.mulPose(Axis.XP.rotationDegrees(20.0F));
            pose.mulPose(Axis.YP.rotationDegrees(30.0F));
            RenderSystem.enableDepthTest();
            RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
            RenderSystem.enableBlend();
            BlockState cauldron = ModBlocks.MIXING_CAULDRON.get().defaultBlockState()
                    .setValue(MixingCauldron.GUI_RENDER, true);
            renderMixingBlock(pose, buffer, cauldron, 0xFF404040);
            if (!fluid.isEmpty()) {
                MixingCauldronRenderer.renderFluidGUI(pose, buffer, fluid, 1.0F, 1.0F, OverlayTexture.NO_OVERLAY);
            }
            pose.popPose();
            if (!overlay.isEmpty()) {
                pose.pushPose();
                pose.translate(x + 14.0F, y + 14.0F, 100.0F);
                pose.scale(8.0F, 8.0F, 8.0F);
                pose.last().normal().rotate(Axis.YP.rotationDegrees(-45.0F));
                minecraft.getItemRenderer().renderStatic(overlay, ItemDisplayContext.GUI, LightTexture.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY, pose, buffer, minecraft.level, 1);
                pose.popPose();
            }
            buffer.endBatch();
            RenderSystem.enableDepthTest();
            Lighting.setupFor3DItems();
        };
    }
}
