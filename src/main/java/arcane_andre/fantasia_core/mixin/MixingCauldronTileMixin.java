package arcane_andre.fantasia_core.mixin;

import arcane_andre.fantasia_core.FantasiaCore;
import net.joefoxe.hexerei.data.recipes.MixingCauldronRecipe;
import net.joefoxe.hexerei.tileentity.MixingCauldronTile;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.Optional;

@Mixin(value = MixingCauldronTile.class, remap = false)
public abstract class MixingCauldronTileMixin {

    @Shadow public int craftDelay;
    @Shadow private boolean crafted;
    @Shadow public abstract ItemStack getItemStackInSlot(int slot);
    @Shadow public abstract FluidStack getFluidStack();

    @Unique private int fantasia$fluidToConsume = 0;
    @Unique private int fantasia$fluidBeforeCraft = 0;
    @Unique private boolean fantasia$recipeFound = false;

    /**
     * @author MrArcaneAndre
     * @reason Captures fluid state before Hexerei's craft method processing to ensure exact JSON fluid consumption
     */
    @Inject(method = "craft", at = @At("HEAD"))
    private void captureFluidDataBeforeCraft(CallbackInfo ci) {
        if (this.craftDelay >= 100 && !this.crafted) {
            MixingCauldronTile tile = (MixingCauldronTile) (Object) this;
            Level world = tile.getLevel();

            if (world != null) {
                SimpleContainer inv = new SimpleContainer(10);
                for (int i = 0; i < 8; ++i) {
                    inv.setItem(i, this.getItemStackInSlot(i));
                }

                Optional<MixingCauldronRecipe> recipe = world.getRecipeManager().getRecipeFor(
                        MixingCauldronRecipe.Type.INSTANCE,
                        inv,
                        world
                );

                FluidStack currentFluid = this.getFluidStack();

                if (recipe.isPresent() && !currentFluid.isEmpty()) {
                    this.fantasia$fluidToConsume = recipe.get().getFluidLevelsConsumed();
                    this.fantasia$fluidBeforeCraft = currentFluid.getAmount();
                    this.fantasia$recipeFound = true;

                    // FantasiaCore.LOGGER.info("[FANTASIA] HEAD: Recipe detected. Current fluid: {}mb | Expected consumption: {}mb",
                    //        this.fantasia$fluidBeforeCraft, this.fantasia$fluidToConsume);
                } else {
                    this.fantasia$recipeFound = false;
                }
            }
        }
    }

    /**
     * @author MrArcaneAndre
     * @reason Adjusts and syncs the remaining fluid exactly to match the custom recipe parameters
     */
    @Inject(method = "craft", at = @At("TAIL"))
    private void adjustFluidConsumptionAfterCraft(CallbackInfo ci) {
        if (this.fantasia$recipeFound) {
            FluidStack currentFluid = this.getFluidStack();
            MixingCauldronTile tile = (MixingCauldronTile) (Object) this;
            Level world = tile.getLevel();

            int targetAmount = Math.max(0, this.fantasia$fluidBeforeCraft - this.fantasia$fluidToConsume);

            if (currentFluid != null && !currentFluid.isEmpty()) {
                int amountBeforeAdjustment = currentFluid.getAmount();
                currentFluid.setAmount(targetAmount);

                // FantasiaCore.LOGGER.info("[FANTASIA] TAIL: Fluid adjusted from {}mb to {}mb (Exact JSON target)",
                //        amountBeforeAdjustment, targetAmount);
            }

            tile.setChanged();

            if (world != null && !world.isClientSide) {
                world.sendBlockUpdated(tile.getBlockPos(), tile.getBlockState(), tile.getBlockState(), 3);
            }

            this.fantasia$recipeFound = false;
            this.fantasia$fluidToConsume = 0;
            this.fantasia$fluidBeforeCraft = 0;
        }
    }
}