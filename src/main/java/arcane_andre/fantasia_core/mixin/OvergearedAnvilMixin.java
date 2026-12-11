package arcane_andre.fantasia_core.mixin;

import arcane_andre.fantasia_core.attribute.OvergearedAttributes;
import net.minecraft.world.entity.player.Player;
import net.stirdrem.overgeared.block.entity.AbstractSmithingAnvilBlockEntity;
import net.stirdrem.overgeared.recipe.ForgingRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractSmithingAnvilBlockEntity.class, remap = false)
public abstract class OvergearedAnvilMixin {

    @Shadow protected Player player;

    @Redirect(method = {"tick", "increaseForgingProgress"},
            at = @At(value = "INVOKE", target = "Lnet/stirdrem/overgeared/recipe/ForgingRecipe;getHammeringRequired()I"))
    private int fantasia$requiredHits(ForgingRecipe recipe) {
        return OvergearedAttributes.requiredHits(this.player, recipe.getHammeringRequired());
    }

    @Inject(method = "getRequiredProgress", at = @At("RETURN"), cancellable = true)
    private void fantasia$requiredProgress(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(OvergearedAttributes.requiredHits(this.player, cir.getReturnValue()));
    }
}
