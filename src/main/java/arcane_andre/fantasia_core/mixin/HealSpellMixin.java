package arcane_andre.fantasia_core.mixin;

import arcane_andre.fantasia_core.FantasiaCore;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.spells.holy.HealSpell;
import net.minecraft.sounds.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.util.Optional;

@Mixin(value = HealSpell.class, remap = false)
public class HealSpellMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onInitTail(CallbackInfo ci) {
        try {
            Class<?> currentClass = this.getClass();
            Field castTimeField = null;

            while (currentClass != null && castTimeField == null) {
                try {
                    castTimeField = currentClass.getDeclaredField("castTime");
                } catch (NoSuchFieldException e) {
                    currentClass = currentClass.getSuperclass();
                }
            }

            if (castTimeField != null) {
                castTimeField.setAccessible(true);
                castTimeField.setInt(this, 40);
            }
        } catch (Exception e) {
            FantasiaCore.LOGGER.error("[Fantasia Core] Failed to inject castTime via reflection: {}", e.getMessage());
        }
    }

    @Inject(method = "getCastType", at = @At("HEAD"), cancellable = true)
    private void onGetCastTypeHead(CallbackInfoReturnable<CastType> cir) {
        cir.setReturnValue(CastType.LONG);
    }

    @Inject(method = "getCastStartAnimation", at = @At("HEAD"), cancellable = true)
    private void onGetCastStartAnimationHead(CallbackInfoReturnable<AnimationHolder> cir) {
        cir.setReturnValue(SpellAnimations.ANIMATION_LONG_CAST);
    }
}