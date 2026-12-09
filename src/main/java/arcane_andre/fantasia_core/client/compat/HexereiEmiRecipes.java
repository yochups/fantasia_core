package arcane_andre.fantasia_core.client.compat;

import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.forge.ForgeEmiStack;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.joefoxe.hexerei.block.ModBlocks;
import net.joefoxe.hexerei.data.recipes.AddToCandleRecipe;
import net.joefoxe.hexerei.data.recipes.BookOfShadowsRecipe;
import net.joefoxe.hexerei.data.recipes.CrowFluteRecipe;
import net.joefoxe.hexerei.data.recipes.DipperRecipe;
import net.joefoxe.hexerei.data.recipes.KeychainRecipe;
import net.joefoxe.hexerei.data.recipes.WoodcutterRecipe;
import net.joefoxe.hexerei.integration.jei.BloodSigilRecipeJEI;
import net.joefoxe.hexerei.integration.jei.BottlingRecipeJEI;
import net.joefoxe.hexerei.integration.jei.PlantPickingRecipeJEI;
import net.joefoxe.hexerei.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

class HexereiEmiRecipes {

    private static final ResourceLocation CANDLE_TEXTURE = texture("add_to_candle_gui_jei");
    private static final ResourceLocation FLUTE_TEXTURE = texture("crow_flute_dye_gui_jei");
    private static final ResourceLocation RACK_TEXTURE = texture("drying_rack_jei");
    private static final ResourceLocation DIPPER_TEXTURE = texture("dipper_jei");
    private static final ResourceLocation BOTTLING_TEXTURE = texture("bottling_gui_jei");
    private static final ResourceLocation BLOOD_TEXTURE = texture("blood_sigil_gui_jei");
    private static final ResourceLocation PICKING_TEXTURE = texture("plant_picking_gui_jei");
    private static final int[][] CRAFTING_POSITIONS = {{15, 19}, {33, 19}, {51, 19}, {15, 37}, {33, 37},
            {51, 37}, {15, 55}, {33, 55}, {51, 55}};
    private static final int[][] CRAFTING_OUTPUT = {{109, 37}};

    private static final EmiRecipeCategory ADD_TO_CANDLE = category("add_to_candle", ModItems.CANDLE.get(), "Adding to Candles");
    private static final EmiRecipeCategory CROW_FLUTE = category("crow_flute_dye", ModItems.CROW_FLUTE.get(), "Crow Flute Crafting");
    private static final EmiRecipeCategory BOOK_OF_SHADOWS = category("book_of_shadows_dye", ModItems.BOOK_OF_SHADOWS.get(), "Book of Shadows Crafting");
    private static final EmiRecipeCategory KEYCHAIN = category("keychain_apply", ModItems.BROOM_KEYCHAIN.get(), "Keychain Attach");
    private static final EmiRecipeCategory DIPPER = category("dipper", ModBlocks.CANDLE_DIPPER.get(), "block.hexerei.candle_dipper", true);
    private static final EmiRecipeCategory WOODCUTTER = category("woodcutter", ModBlocks.WILLOW_WOODCUTTER.get(), "hexerei.container.woodcutter", true);
    private static final EmiRecipeCategory BOTTLING = category("bottling", ModItems.BLOOD_BOTTLE.get(), "gui.jei.category.bottling", true);
    private static final EmiRecipeCategory BLOOD_SIGIL = category("blood_sigil", ModItems.BLOOD_SIGIL.get(), "gui.jei.category.blood_sigil", true);
    private static final EmiRecipeCategory PLANT_PICKING = category("plant_picking", ModBlocks.MANDRAKE_PLANT.get(), "gui.jei.category.plant_picking", true);

    static void register(EmiRegistry registry) {
        registry.addCategory(ADD_TO_CANDLE);
        registry.addCategory(CROW_FLUTE);
        registry.addCategory(BOOK_OF_SHADOWS);
        registry.addCategory(KEYCHAIN);
        registry.addCategory(DIPPER);
        registry.addCategory(WOODCUTTER);
        registry.addCategory(BOTTLING);
        registry.addCategory(BLOOD_SIGIL);
        registry.addCategory(PLANT_PICKING);

        registry.addWorkstation(ADD_TO_CANDLE, EmiStack.of(ModItems.CANDLE.get()));
        registry.addWorkstation(CROW_FLUTE, EmiStack.of(ModItems.CROW_FLUTE.get()));
        registry.addWorkstation(BOOK_OF_SHADOWS, EmiStack.of(ModItems.BOOK_OF_SHADOWS.get()));
        registry.addWorkstation(KEYCHAIN, EmiStack.of(ModItems.BROOM_KEYCHAIN.get()));
        registry.addWorkstation(DIPPER, EmiStack.of(ModBlocks.CANDLE_DIPPER.get()));
        registry.addWorkstation(DIPPER, EmiStack.of(ModBlocks.MIXING_CAULDRON.get()));
        registry.addWorkstation(WOODCUTTER, EmiStack.of(ModBlocks.WILLOW_WOODCUTTER.get()));
        registry.addWorkstation(WOODCUTTER, EmiStack.of(ModBlocks.MAHOGANY_WOODCUTTER.get()));
        registry.addWorkstation(WOODCUTTER, EmiStack.of(ModBlocks.WITCH_HAZEL_WOODCUTTER.get()));
        registry.addWorkstation(BOTTLING, EmiStack.of(ModBlocks.MIXING_CAULDRON.get()));
        registry.addWorkstation(BLOOD_SIGIL, EmiStack.of(ModBlocks.MIXING_CAULDRON.get()));

        boolean hasKeychainRecipe = false;
        for (CraftingRecipe recipe : registry.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            if (recipe instanceof AddToCandleRecipe candle) {
                registry.addRecipe(new View(ADD_TO_CANDLE, id("add_to_candle", candle.getId()), CANDLE_TEXTURE,
                        144, 86, ingredients(candle.getInputs()), List.of(EmiStack.of(candle.getOutput())),
                        CRAFTING_POSITIONS, CRAFTING_OUTPUT, candle.getOutput().getHoverName(), widgets -> {}));
            } else if (recipe instanceof CrowFluteRecipe flute) {
                registry.addRecipe(new View(CROW_FLUTE, id("crow_flute_dye", flute.getId()), FLUTE_TEXTURE,
                        144, 86, ingredients(flute.getInputs()), List.of(EmiStack.of(flute.getOutput())),
                        CRAFTING_POSITIONS, CRAFTING_OUTPUT, flute.getOutput().getHoverName(), widgets -> {}));
            } else if (recipe instanceof BookOfShadowsRecipe book) {
                registry.addRecipe(new View(BOOK_OF_SHADOWS, id("book_of_shadows_dye", book.getId()), FLUTE_TEXTURE,
                        144, 86, ingredients(book.getInputs()), List.of(EmiStack.of(book.getOutput())),
                        CRAFTING_POSITIONS, CRAFTING_OUTPUT, book.getOutput().getHoverName(), widgets -> {}));
            } else if (recipe instanceof KeychainRecipe) {
                hasKeychainRecipe = true;
            }
        }

        if (hasKeychainRecipe) {
            ItemStack example = new ItemStack(Items.DIAMOND);
            ItemStack attached = new ItemStack(ModItems.BROOM_KEYCHAIN.get());
            CompoundTag item = new CompoundTag();
            item.putByte("Slot", (byte) 0);
            example.save(item);
            ListTag items = new ListTag();
            items.add(item);
            attached.getOrCreateTag().put("Items", items);
            registry.addRecipe(new View(KEYCHAIN, new ResourceLocation("fantasia_core", "hexerei/keychain_attach"),
                    CANDLE_TEXTURE, 144, 86, List.of(EmiStack.of(ModItems.BROOM_KEYCHAIN.get()), EmiStack.of(example)),
                    List.of(EmiStack.of(attached)), new int[][]{{15, 19}, {33, 19}}, CRAFTING_OUTPUT,
                    Component.literal("Keychain Attach"), widgets ->
                    widgets.addTooltipText(List.of(Component.literal("Any item can be attached")), 33, 19, 16, 16)));
        }

        for (DipperRecipe recipe : registry.getRecipeManager().getAllRecipesFor(DipperRecipe.Type.INSTANCE)) {
            FluidStack fluid = recipe.getLiquid().copy();
            if (recipe.getFluidLevelsConsumed() > 0) {
                fluid.setAmount(Math.min(2000, recipe.getFluidLevelsConsumed()));
            }
            List<EmiIngredient> inputs = new ArrayList<>(ingredients(recipe.getIngredients()));
            EmiIngredient fluidInput = EmiIngredient.of(recipe.getFluidIngredient().getMatchingFluidStacks().stream()
                    .map(stack -> {
                        FluidStack match = stack.copy();
                        match.setAmount(fluid.getAmount());
                        return ForgeEmiStack.of(match);
                    }).toList());
            if (!fluid.isEmpty()) {
                inputs.add(fluidInput);
            }
            registry.addRecipe(new View(DIPPER, recipe.getId(), DIPPER_TEXTURE, 100, 92,
                    inputs, List.of(EmiStack.of(recipe.getOutput())), new int[][]{{15, 14}},
                    new int[][]{{69, 23}}, recipe.getOutput().getHoverName(), widgets -> {
                        if (!fluid.isEmpty()) {
                            widgets.addTank(fluidInput, 17, 35, 12, 10,
                                    Math.max(1, fluid.getAmount())).drawBack(false);
                        }
                        addSmallText(widgets, Component.translatable("gui.jei.category.dipper.times_dipped_1"), 6, 56, 0x808080);
                        addSmallText(widgets, Component.translatable("gui.jei.category.dipper.result", recipe.getNumberOfDips()), 65, 56, 0x808080);
                        addSmallText(widgets, Component.translatable("gui.jei.category.dipper.dip_time_1"), 6, 68, 0x808080);
                        addSmallText(widgets, Component.translatable("gui.jei.category.dipper.resultSeconds", seconds(recipe.getDippingTime())), 65, 68, 0x808080);
                        addSmallText(widgets, Component.translatable("gui.jei.category.dipper.dry_time_1"), 6, 80, 0x808080);
                        addSmallText(widgets, Component.translatable("gui.jei.category.dipper.resultSeconds", seconds(recipe.getDryingTime())), 65, 80, 0x808080);
                    }));
        }

        for (WoodcutterRecipe recipe : registry.getRecipeManager().getAllRecipesFor(WoodcutterRecipe.Type.INSTANCE)) {
            ItemStack output = recipe.getResultItem(Minecraft.getInstance().level.registryAccess());
            registry.addRecipe(new View(WOODCUTTER, recipe.getId(), RACK_TEXTURE, 100, 53,
                    List.of(EmiIngredient.of(recipe.getIngredients().get(0), recipe.ingredientCount)),
                    List.of(EmiStack.of(output)), new int[][]{{14, 16}}, new int[][]{{70, 16}},
                    output.getHoverName(), widgets -> {}));
        }

        for (var recipe : BottlingRecipeJEI.getRecipeList(registry.getRecipeManager())) {
            List<EmiStack> fluids = recipe.getFluid().getMatchingFluidStacks().stream()
                    .map(ForgeEmiStack::of).toList();
            if (fluids.isEmpty()) {
                continue;
            }
            EmiIngredient fluid = EmiIngredient.of(fluids);
            registry.addRecipe(new View(BOTTLING, recipe.getId(), BOTTLING_TEXTURE, 126, 59,
                    List.of(EmiIngredient.of(recipe.getInput()), fluid),
                    List.of(EmiStack.of(recipe.getResultItem())), new int[][]{{14, 24}},
                    new int[][]{{96, 24}}, recipe.getResultItem().getHoverName(), widgets ->
                    widgets.addTank(fluid, 62, 24, 16, 16, 2000).drawBack(false)));
        }

        int index = 0;
        for (BloodSigilRecipeJEI recipe : BloodSigilRecipeJEI.getRecipeList()) {
            EmiStack fluid = ForgeEmiStack.of(recipe.getOutputFluid());
            registry.addRecipe(new View(BLOOD_SIGIL, new ResourceLocation("fantasia_core", "hexerei/blood_sigil_" + index++),
                    BLOOD_TEXTURE, 126, 59, List.of(EmiStack.of(recipe.getInput())), List.of(fluid),
                    new int[][]{{14, 24}}, new int[0][0], recipe.getOutputFluid().getDisplayName(), widgets ->
                    widgets.addTank(fluid, 96, 24, 16, 16, 500).drawBack(false)));
        }

        index = 0;
        for (PlantPickingRecipeJEI recipe : PlantPickingRecipeJEI.getRecipeList()) {
            registry.addRecipe(new View(PLANT_PICKING, new ResourceLocation("fantasia_core", "hexerei/plant_picking_" + index++),
                    PICKING_TEXTURE, 189, 59, List.of(EmiStack.of(recipe.getInput())),
                    List.of(EmiStack.of(recipe.getOutputItem()), EmiStack.of(recipe.getOutputItem2())),
                    new int[][]{{15, 24}}, new int[][]{{129, 24}, {158, 24}},
                    recipe.getInput().getHoverName(), widgets -> {}));
        }
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation("hexerei", "textures/gui/" + name + ".png");
    }

    private static ResourceLocation id(String category, ResourceLocation recipe) {
        return new ResourceLocation("fantasia_core", "hexerei/" + category + "/" + recipe.getNamespace() + "/" + recipe.getPath());
    }

    private static EmiRecipeCategory category(String path, ItemLike icon, String title) {
        return category(path, icon, title, false);
    }

    private static EmiRecipeCategory category(String path, ItemLike icon, String title, boolean translated) {
        return new EmiRecipeCategory(new ResourceLocation("hexerei", path), EmiStack.of(icon)) {
            @Override
            public Component getName() {
                return translated ? Component.translatable(title) : Component.literal(title);
            }
        };
    }

    private static List<EmiIngredient> ingredients(List<Ingredient> ingredients) {
        return ingredients.stream().map(EmiIngredient::of).toList();
    }

    private static String seconds(int ticks) {
        return ticks % 20 == 0 ? Integer.toString(ticks / 20) : Float.toString(ticks / 20.0F);
    }

    private static void addSmallText(WidgetHolder widgets, Component text, int x, int y, int color) {
        widgets.addDrawable(x, y, 90, 8, (graphics, left, top, delta) -> {
            graphics.pose().pushPose();
            graphics.pose().translate(left, top, 0);
            graphics.pose().scale(0.6F, 0.6F, 1.0F);
            graphics.drawString(Minecraft.getInstance().font, text, 0, 0, color, false);
            graphics.pose().popPose();
        });
    }

    private record View(EmiRecipeCategory category, ResourceLocation id, ResourceLocation texture, int width, int height,
                        List<EmiIngredient> inputs, List<EmiStack> outputs, int[][] inputPositions, int[][] outputPositions,
                        Component name, Consumer<WidgetHolder> extras) implements EmiRecipe {

        @Override
        public EmiRecipeCategory getCategory() {
            return category;
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public List<EmiIngredient> getInputs() {
            return inputs;
        }

        @Override
        public List<EmiStack> getOutputs() {
            return outputs;
        }

        @Override
        public int getDisplayWidth() {
            return width;
        }

        @Override
        public int getDisplayHeight() {
            return height;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addTexture(texture, 0, 0, width, height, 0, 0);
            for (int i = 0; i < inputs.size() && i < inputPositions.length; ++i) {
                widgets.addSlot(inputs.get(i), inputPositions[i][0], inputPositions[i][1]).drawBack(false);
            }
            for (int i = 0; i < outputs.size() && i < outputPositions.length; ++i) {
                widgets.addSlot(outputs.get(i), outputPositions[i][0], outputPositions[i][1]).drawBack(false).recipeContext(this);
            }
            addSmallText(widgets, name, 5, 4, 0x404040);
            extras.accept(widgets);
        }
    }
}
