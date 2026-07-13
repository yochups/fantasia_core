package arcane_andre.fantasia_core.client.event;

import arcane_andre.fantasia_core.FantasiaCore;
import arcane_andre.fantasia_core.block.entity.ModBlockEntities;
import arcane_andre.fantasia_core.client.renderer.KnowledgeIdolRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = FantasiaCore.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModClientEvents {

    @SubscribeEvent
    public static void registerRenderers(final EntityRenderersEvent.RegisterRenderers event) {

        event.registerBlockEntityRenderer(
                ModBlockEntities.KNOWLEDGE_IDOL.get(),
                context -> new KnowledgeIdolRenderer()
        );
    }
}