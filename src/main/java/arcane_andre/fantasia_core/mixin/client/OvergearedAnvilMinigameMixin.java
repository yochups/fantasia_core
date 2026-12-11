package arcane_andre.fantasia_core.mixin.client;

import arcane_andre.fantasia_core.attribute.OvergearedAttributes;
import arcane_andre.fantasia_core.client.event.ScreenShakeEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.stirdrem.overgeared.event.AnvilMinigameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AnvilMinigameEvents.class, remap = false)
public abstract class OvergearedAnvilMinigameMixin {

    @Shadow public static int perfectZoneStart;
    @Shadow public static int perfectZoneEnd;
    @Shadow public static int goodZoneStart;
    @Shadow public static int goodZoneEnd;
    @Shadow public static float perfectZoneSize;

    @Inject(method = "setupForQuality", at = @At("TAIL"))
    private static void fantasia$widenZones(String quality, CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        double precision = player.getAttributeValue(OvergearedAttributes.FORGING_PRECISION.get());
        int perfectBonus = (int) Math.round((perfectZoneEnd - perfectZoneStart) * precision / 2.0);
        int goodBonus = (int) Math.round((goodZoneEnd - goodZoneStart) * precision / 2.0);
        perfectZoneStart = Math.max(0, perfectZoneStart - perfectBonus);
        perfectZoneEnd = Math.min(100, perfectZoneEnd + perfectBonus);
        goodZoneStart = Math.max(0, goodZoneStart - goodBonus);
        goodZoneEnd = Math.min(100, goodZoneEnd + goodBonus);
        perfectZoneSize = perfectZoneEnd - perfectZoneStart;
    }

    @Inject(method = "handleHit", at = @At("HEAD"))
    private static void fantasia$shakeAnvil(CallbackInfoReturnable<String> cir) {
        ScreenShakeEvents.start(0.4F, 6);
    }
}
