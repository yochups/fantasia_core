package arcane_andre.fantasia_core.item;

import arcane_andre.fantasia_core.block.ModBlocks;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, "fantasia_core");

    public static final RegistryObject<Item> KNOWLEDGE_IDOL_ITEM = ITEMS.register("knowledge_idol",
            () -> new KnowledgeIdolBlockItem(ModBlocks.KNOWLEDGE_IDOL.get(), new Item.Properties()));
}