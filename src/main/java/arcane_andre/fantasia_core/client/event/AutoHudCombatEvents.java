package arcane_andre.fantasia_core.client.event;

import arcane_andre.fantasia_core.FantasiaCore;
import mod.crend.autohud.component.Component;
import mod.crend.autohud.component.Components;
import mod.crend.autohud.component.state.ComponentState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = FantasiaCore.MOD_ID, value = Dist.CLIENT)
public class AutoHudCombatEvents {

    private static LocalPlayer previousPlayer;
    private static ComponentState combatState;
    private static boolean targeted;
    private static float previousHealth;
    private static int previousHurtTime;

    public static void setTargeted(boolean value) {
        targeted = value;
    }

    @SubscribeEvent
    public static void updateHealthBar(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !ModList.get().isLoaded("autohud")) {
            return;
        }

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || Components.Health == null) {
            previousPlayer = null;
            targeted = false;
            return;
        }

        if (player != previousPlayer) {
            previousPlayer = player;
            previousHealth = player.getHealth();
            previousHurtTime = player.hurtTime;
            targeted = false;
        }

        Component health = Components.Health;
        if (combatState == null) {
            combatState = new ComponentState(health) {
                @Override
                public void update() {
                }
            };
        }
        if (health.state != combatState) {
            health.state = combatState;
        }

        if (targeted || player.getHealth() != previousHealth || player.hurtTime > previousHurtTime) {
            health.revealCombined(100);
        }
        previousHealth = player.getHealth();
        previousHurtTime = player.hurtTime;
    }
}
