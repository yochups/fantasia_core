package arcane_andre.fantasia_core.item;

import arcane_andre.fantasia_core.block.ModBlocks;
import arcane_andre.fantasia_core.block.entity.ModBlockEntities;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public class KnowledgeIdolBlockItem extends BlockItem {

    public KnowledgeIdolBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new KnowledgeIdolItemClientExtensions(ModBlocks.KNOWLEDGE_IDOL::get, ModBlockEntities.KNOWLEDGE_IDOL::get));
    }
}