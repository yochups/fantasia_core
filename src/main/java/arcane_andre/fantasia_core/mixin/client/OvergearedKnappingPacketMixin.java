package arcane_andre.fantasia_core.mixin.client;

import arcane_andre.fantasia_core.client.event.ScreenShakeEvents;
import net.stirdrem.overgeared.networking.packet.KnappingChipC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = KnappingChipC2SPacket.class, remap = false)
public abstract class OvergearedKnappingPacketMixin {

    @Inject(method = "<init>(I)V", at = @At("RETURN"))
    private void fantasia$shakeKnapping(int index, CallbackInfo ci) {
        ScreenShakeEvents.start(0.2F, 4);
    }
}
