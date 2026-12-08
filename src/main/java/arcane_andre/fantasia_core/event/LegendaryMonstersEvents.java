package arcane_andre.fantasia_core.event;

import arcane_andre.fantasia_core.FantasiaCore;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = FantasiaCore.MOD_ID)
public class LegendaryMonstersEvents {

    private static final ResourceLocation SOUL_FRACTURE = new ResourceLocation("legendary_monsters", "soul_fracture");

    @SubscribeEvent
    public static void preventSoulFracture(MobEffectEvent.Applicable event) {
        if (SOUL_FRACTURE.equals(ForgeRegistries.MOB_EFFECTS.getKey(event.getEffectInstance().getEffect()))) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void clearSoulFracture(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof LivingEntity living) {
            MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(SOUL_FRACTURE);
            if (effect != null) {
                living.removeEffect(effect);
            }
        }
    }
}
