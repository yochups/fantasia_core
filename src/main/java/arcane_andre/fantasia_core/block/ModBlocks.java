package arcane_andre.fantasia_core.block;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, "fantasia_core");

    public static final RegistryObject<Block> KNOWLEDGE_IDOL = BLOCKS.register("knowledge_idol",
            () -> new KnowledgeIdolBlock(BlockBehaviour.Properties.of()
                    .strength(3.5F)
                    .sound(SoundType.STONE)
                    .noOcclusion()
                    .dynamicShape()));
}