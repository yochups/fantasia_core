package arcane_andre.fantasia_core.mixin;

import net.stirdrem.overgeared.recipe.RockKnappingRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = RockKnappingRecipe.class, remap = false)
public interface OvergearedKnappingRecipeAccessor {

    @Accessor("mirrored")
    boolean fantasia$isMirrored();
}
