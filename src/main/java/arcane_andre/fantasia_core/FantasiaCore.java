package arcane_andre.fantasia_core;

import arcane_andre.fantasia_core.block.ModBlocks;
import arcane_andre.fantasia_core.block.entity.ModBlockEntities;
import arcane_andre.fantasia_core.item.ModItems;
import arcane_andre.fantasia_core.network.CombatNetwork;
import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod(FantasiaCore.MOD_ID)
public class FantasiaCore {

    public static final String MOD_ID = "fantasia_core";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FantasiaCore() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        modEventBus.addListener(this::addCreative);
        CombatNetwork.register();
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {

        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModItems.KNOWLEDGE_IDOL_ITEM);
        }
    }
}
