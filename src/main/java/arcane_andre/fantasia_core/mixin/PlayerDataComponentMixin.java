package arcane_andre.fantasia_core.mixin;

import com.bibireden.playerex.components.player.PlayerDataComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = PlayerDataComponent.class, remap = false)
public class PlayerDataComponentMixin {

    @ModifyVariable(
            method = "addRefundablePoints",
            at = @At(value = "STORE"),
            ordinal = 0
    )

    private double removeRefundLimit(double originalMax) {
        return 64.0;
    }
}