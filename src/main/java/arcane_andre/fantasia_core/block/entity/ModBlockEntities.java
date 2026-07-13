package arcane_andre.fantasia_core.block.entity;

import arcane_andre.fantasia_core.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "fantasia_core");

    public static final RegistryObject<BlockEntityType<KnowledgeIdolBlockEntity>> KNOWLEDGE_IDOL =
            BLOCK_ENTITIES.register("knowledge_idol", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new KnowledgeIdolBlockEntity(ModBlockEntities.KNOWLEDGE_IDOL.get(), pos, state),
                    ModBlocks.KNOWLEDGE_IDOL.get()
            ).build(null));
}