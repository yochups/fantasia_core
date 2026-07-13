package arcane_andre.fantasia_core.mixin.client;

import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier;
import net.bettercombat.client.animation.PoseSubStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = PoseSubStack.class, remap = false)
public abstract class PoseSubStackMixin {

    @Redirect(
            method = "setPose",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/kosmx/playerAnim/api/layered/ModifierLayer;replaceAnimationWithFade(Ldev/kosmx/playerAnim/api/layered/modifier/AbstractFadeModifier;Ldev/kosmx/playerAnim/api/layered/IAnimation;)V"
            )
    )

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void fantasia$forceInstantAnimation(ModifierLayer instance, AbstractFadeModifier fade, IAnimation anim) {
        instance.setAnimation(anim);
    }
}