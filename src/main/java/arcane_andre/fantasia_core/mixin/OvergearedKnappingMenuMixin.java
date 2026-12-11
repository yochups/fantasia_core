package arcane_andre.fantasia_core.mixin;

import arcane_andre.fantasia_core.attribute.OvergearedAttributes;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.stirdrem.overgeared.recipe.ModRecipeTypes;
import net.stirdrem.overgeared.recipe.RockKnappingRecipe;
import net.stirdrem.overgeared.screen.RockKnappingMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RockKnappingMenu.class, remap = false)
public abstract class OvergearedKnappingMenuMixin {

    @Shadow @Final private Container craftingGrid;
    @Shadow @Final private Container resultContainer;
    @Shadow @Final private Level level;
    @Shadow @Final private RecipeManager recipeManager;
    @Shadow @Final private Player player;
    @Shadow private ItemStack inputRock;
    @Shadow private boolean rockConsumed;

    @Inject(method = "updateResult", at = @At("TAIL"))
    private void fantasia$allowFewerChips(CallbackInfo ci) {
        int allowance = (int) player.getAttributeValue(OvergearedAttributes.KNAPPING_EFFICIENCY.get());
        if (level.isClientSide || allowance <= 0 || !rockConsumed || !resultContainer.getItem(0).isEmpty()) {
            return;
        }
        for (RockKnappingRecipe recipe : recipeManager.getAllRecipesFor(ModRecipeTypes.KNAPPING.get())) {
            if (!recipe.getIngredient().test(inputRock)) {
                continue;
            }
            boolean[][] pattern = recipe.getPattern();
            boolean mirrored = ((OvergearedKnappingRecipeAccessor) recipe).fantasia$isMirrored();
            for (int y = 0; y <= 3 - pattern.length; ++y) {
                for (int x = 0; x <= 3 - pattern[0].length; ++x) {
                    if (matches(pattern, x, y, false, allowance) || mirrored && matches(pattern, x, y, true, allowance)) {
                        resultContainer.setItem(0, recipe.getResultItem(level.registryAccess()).copy());
                        ((RockKnappingMenu) (Object) this).broadcastChanges();
                        return;
                    }
                }
            }
        }
    }

    private boolean matches(boolean[][] pattern, int offsetX, int offsetY, boolean mirror, int allowance) {
        int missing = 0;
        for (int y = 0; y < 3; ++y) {
            for (int x = 0; x < 3; ++x) {
                boolean inside = x >= offsetX && x < offsetX + pattern[0].length
                        && y >= offsetY && y < offsetY + pattern.length;
                int patternX = mirror ? pattern[0].length - 1 - (x - offsetX) : x - offsetX;
                boolean shouldBeUnchipped = inside && pattern[y - offsetY][patternX];
                boolean unchipped = craftingGrid.getItem(y * 3 + x).isEmpty();
                if (unchipped && !shouldBeUnchipped) {
                    if (++missing > allowance) {
                        return false;
                    }
                } else if (!unchipped && shouldBeUnchipped) {
                    return false;
                }
            }
        }
        return true;
    }
}
