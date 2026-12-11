package arcane_andre.fantasia_core.client.event;

import arcane_andre.fantasia_core.FantasiaCore;
import arcane_andre.fantasia_core.config.ClientConfig;
import arcane_andre.fantasia_core.event.ParryEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = FantasiaCore.MOD_ID, value = Dist.CLIENT)
public class ScreenShakeEvents {

    private static float strength;
    private static int remaining;
    private static int duration;

    public static void start(float amount, int ticks) {
        if (!ClientConfig.SCREEN_SHAKE.get()) {
            return;
        }
        strength = Math.max(strength, amount * ClientConfig.SCREEN_SHAKE_STRENGTH.get().floatValue());
        remaining = Math.max(remaining, ticks);
        duration = Math.max(duration, ticks);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && remaining > 0) {
            --remaining;
            if (remaining == 0) {
                strength = 0.0F;
                duration = 0;
            }
        }
    }

    @SubscribeEvent
    public static void shake(ViewportEvent.ComputeCameraAngles event) {
        if (remaining <= 0) {
            return;
        }
        float phase = (float) (duration - remaining + event.getPartialTick());
        float fade = (float) ((remaining - event.getPartialTick()) / duration);
        event.setYaw(event.getYaw() + (float) Math.sin(phase * 13.7F) * strength * fade);
        event.setPitch(event.getPitch() + (float) Math.cos(phase * 11.3F) * strength * fade);
    }

    @SubscribeEvent
    public static void disconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        strength = 0.0F;
        remaining = 0;
        duration = 0;
        ParryEvents.setClientCapacity(1.0F);
    }
}
