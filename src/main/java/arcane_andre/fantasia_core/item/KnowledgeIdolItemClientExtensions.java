package arcane_andre.fantasia_core.item;

import com.mojang.blaze3d.vertex.PoseStack;
import arcane_andre.fantasia_core.block.entity.KnowledgeIdolBlockEntity;
import arcane_andre.fantasia_core.block.KnowledgeIdolBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class KnowledgeIdolItemClientExtensions implements IClientItemExtensions {
    private final MemoizedSupplier<BlockEntityWithoutLevelRenderer> renderer;

    public KnowledgeIdolItemClientExtensions(Supplier<Block> block, Supplier<BlockEntityType<?>> type) {
        // Criamos o MemoizedSupplier exatamente igual à IronsLib para otimizar a memória
        this.renderer = new MemoizedSupplier<>(() -> new BlockEntityWithoutLevelRenderer(
                Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels()
        ) {
            private KnowledgeIdolBlockEntity dummyBlockEntity;

            @Override
            public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext displayContext, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {

                // Se a nossa entidade falsa não foi criada ainda, instanciamos ela
                if (this.dummyBlockEntity == null) {
                    var state = block.get().defaultBlockState().setValue(KnowledgeIdolBlock.Y_POS, 0);
                    var created = type.get().create(BlockPos.ZERO, state);
                    if (created instanceof KnowledgeIdolBlockEntity customEntity) {
                        this.dummyBlockEntity = customEntity;
                    }
                }

                if (this.dummyBlockEntity != null) {
                    // O PULO DO GATO QUE ESTAVA FALTANDO:
                    // Se o Minecraft já carregou o mundo do cliente, nós injetamos o level na BlockEntity!
                    // Isso impede que o modelo fique transparente no inventário.
                    if (Minecraft.getInstance().level != null && this.dummyBlockEntity.getLevel() == null) {
                        this.dummyBlockEntity.setLevel(Minecraft.getInstance().level);
                    }

                    // Chama o renderizador idêntico ao comando descompilado do Iron's Spells
                    Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(
                            this.dummyBlockEntity, poseStack, buffer, packedLight, packedOverlay
                    );
                }
            }
        });
    }

    @Override
    public @NotNull BlockEntityWithoutLevelRenderer getCustomRenderer() {
        return this.renderer.get();
    }
}