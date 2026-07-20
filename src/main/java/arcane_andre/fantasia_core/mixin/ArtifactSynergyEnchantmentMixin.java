package arcane_andre.fantasia_core.mixin;

import net.firefoxsalesman.dungeonsmobs.gear.enchantments.melee.ArtifactSynergyEnchantment;
import net.firefoxsalesman.dungeonsmobs.gear.registry.DamageSourceInit;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ArtifactSynergyEnchantment.class, remap = false)
public class ArtifactSynergyEnchantmentMixin {

    // DungeonsMobs compatibility
    // It worked better now
    @Inject(
            method = "onArtifactSynergyAttack",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void preventNullCrash(LivingDamageEvent event, CallbackInfo ci) {
        if (DamageSourceInit.OFFHAND == null) {
            ci.cancel();
        }
    }
}