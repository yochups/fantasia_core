package arcane_andre.fantasia_core.mixin;

import net.joefoxe.hexerei.client.renderer.entity.custom.OwlEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = OwlEntity.class, remap = false)
public class OwlEntityMixin {

    @ModifyConstant(method = "m_6518_", constant = @Constant(intValue = 25))
    private int fantasia$skipFavoriteBlock(int attempts) {
        return 0;
    }

    @Redirect(method = "m_8099_", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/goal/GoalSelector;m_25352_(ILnet/minecraft/world/entity/ai/goal/Goal;)V"))
    private void fantasia$skipFavoriteBlockGoal(GoalSelector selector, int priority, Goal goal) {
        if (!(goal instanceof OwlEntity.OwlFavoriteBlockGoal)) {
            selector.addGoal(priority, goal);
        }
    }
}
