package arcane_andre.fantasia_core.mixin;

import java.util.Collection;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "io.ejekta.bountiful.content.BountyCreator", remap = false)
public class BountyCreatorMixin {

    @Unique private int fantasia$objectiveCount;

    @Inject(method = "genObjectives", at = @At("HEAD"), remap = false)
    private void fantasia$resetObjectiveCount(double worth, List<?> rewards, CallbackInfoReturnable<List<?>> cir) {
        fantasia$objectiveCount = 0;
    }

    @Redirect(method = "genObjectives", at = @At(value = "INVOKE", target = "Ljava/util/Collection;isEmpty()Z"), remap = false)
    private boolean fantasia$stopAfterThree(Collection<?> remaining) {
        return fantasia$objectiveCount >= 3 || remaining.isEmpty();
    }

    @Redirect(method = "genObjectives", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", ordinal = 1), remap = false)
    private boolean fantasia$countObjective(List<Object> objectives, Object objective) {
        boolean added = objectives.add(objective);
        if (added) {
            fantasia$objectiveCount++;
        }
        return added;
    }
}
