package arcane_andre.fantasia_core.client.event;

import arcane_andre.fantasia_core.FantasiaCore;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = FantasiaCore.MOD_ID, value = Dist.CLIENT)
public class KingsAndMonstersClientEvents {

    @SubscribeEvent
    public static void hideMobNames(RenderNameTagEvent event) {
        var id = ForgeRegistries.ENTITY_TYPES.getKey(event.getEntity().getType());
        if (event.getEntity() instanceof Mob && id != null && id.getNamespace().equals("kingsandmonsters")) {
            event.setResult(Event.Result.DENY);
        }
    }
}
