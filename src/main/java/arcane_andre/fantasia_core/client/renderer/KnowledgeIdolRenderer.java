package arcane_andre.fantasia_core.client.renderer;

import arcane_andre.fantasia_core.block.KnowledgeIdolBlock;
import arcane_andre.fantasia_core.block.entity.KnowledgeIdolBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class KnowledgeIdolRenderer extends GeoBlockRenderer<KnowledgeIdolBlockEntity> {

    public KnowledgeIdolRenderer() {
        super(new GeoModel<KnowledgeIdolBlockEntity>() {
            @Override
            public ResourceLocation getModelResource(KnowledgeIdolBlockEntity animatable) {
                return ResourceLocation.fromNamespaceAndPath("fantasia_core", "geo/knowledge_idol.geo.json");
            }

            @Override
            public ResourceLocation getTextureResource(KnowledgeIdolBlockEntity animatable) {
                return ResourceLocation.fromNamespaceAndPath("fantasia_core", "textures/block/knowledge_idol.png");
            }

            @Override
            public ResourceLocation getAnimationResource(KnowledgeIdolBlockEntity animatable) {
                return ResourceLocation.fromNamespaceAndPath("fantasia_core", "animations/knowledge_idol.animation.json");
            }
        });
    }

    @Override
    public void actuallyRender(PoseStack poseStack, KnowledgeIdolBlockEntity animatable, BakedGeoModel model, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {

        if (animatable.getBlockState().getValue(KnowledgeIdolBlock.Y_POS) != 0) {
            return;
        }

        super.actuallyRender(poseStack, animatable, model, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }
}