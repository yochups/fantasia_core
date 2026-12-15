package arcane_andre.fantasia_core.mixin.client;

import net.combatroll.client.animation.AnimationRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AnimationRegistry.class, remap = false)
public class CombatRollAnimationMixin {

    @Inject(method = "load", at = @At("TAIL"), remap = false)
    private static void fantasia$registerDash(ResourceManager resourceManager, CallbackInfo ci) {
        ResourceLocation dash = new ResourceLocation("combatroll", "rolling_animations/dash.json");
        if (resourceManager.getResource(dash).isEmpty()
                && AnimationRegistry.animations.containsKey("combatroll:roll")) {
            AnimationRegistry.animations.put("combatroll:dash", AnimationRegistry.animations.get("combatroll:roll"));
        }
    }
}
