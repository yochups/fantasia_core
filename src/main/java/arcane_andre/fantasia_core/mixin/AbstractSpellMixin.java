package arcane_andre.fantasia_core.mixin;

import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.spells.holy.HealSpell;
import net.minecraft.sounds.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(value = AbstractSpell.class, remap = false)
public class AbstractSpellMixin {

    @Inject(method = "getCastStartSound", at = @At("HEAD"), cancellable = true)
    private void onGetCastStartSoundHead(CallbackInfoReturnable<Optional<SoundEvent>> cir) {

        if ((Object) this instanceof HealSpell) {
            cir.setReturnValue(Optional.of(io.redspace.ironsspellbooks.registries.SoundRegistry.CLOUD_OF_REGEN_LOOP.get()));
        }
    }
}