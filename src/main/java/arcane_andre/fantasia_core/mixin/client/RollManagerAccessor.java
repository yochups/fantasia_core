package arcane_andre.fantasia_core.mixin.client;

import net.combatroll.internals.RollManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = RollManager.class, remap = false)
public interface RollManagerAccessor {

    @Accessor("timeSinceLastRoll")
    void fantasia$setTimeSinceLastRoll(int time);
}
