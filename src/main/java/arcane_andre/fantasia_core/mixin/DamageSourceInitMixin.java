package arcane_andre.fantasia_core.mixin;

import net.firefoxsalesman.dungeonsmobs.gear.registry.DamageSourceInit;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DamageSourceInit.class, remap = false)
public class DamageSourceInitMixin {

    // DungeonsMobs compatibility
    // Verify if this mixin is required/necessary
    @Inject(method = "<init>", at = @At("TAIL"))
    private void initializeOffhandOnCreation(CallbackInfo ci) {
        if (DamageSourceInit.OFFHAND == null) {
            DamageSourceInit.OFFHAND = ResourceKey.create(
                    Registries.DAMAGE_TYPE,
                    new ResourceLocation("dungeonsmobs", "offhand")
            );
        }
    }
}