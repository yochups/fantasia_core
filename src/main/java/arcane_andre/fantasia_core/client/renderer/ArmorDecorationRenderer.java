package arcane_andre.fantasia_core.client.renderer;

import arcane_andre.fantasia_core.logic.decoration.ArmorDecorationResourceLocator;
import com.magistuarmory.item.ArmorDecorationItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.GeoBone;

import java.util.List;

public class ArmorDecorationRenderer {

    public static void renderDecorations(LivingEntity entity, ItemStack stack, EquipmentSlot slot,
                                        GeoBone bone, PoseStack poseStack, MultiBufferSource buffer, int light) {

        var tags = ArmorDecorationItem.getDecorationTags(stack);
        List<ArmorDecorationItem.DecorationInfo> decorations = ArmorDecorationItem.createDecorations(tags);

        for (ArmorDecorationItem.DecorationInfo info : decorations) {
            ModelLayerLocation layerLocation = ArmorDecorationResourceLocator.getLayerLocation(info);
            ModelPart fullModel = ArmorDecorationModelCache.getModel(layerLocation);

            if (fullModel == null) continue;

            ModelPart partToRender = getPartForSpecificBone(fullModel, slot, bone.getName());

            int color = info.color();
            float r = (float) (color >> 16 & 255) / 255.0F;
            float g = (float) (color >> 8 & 255) / 255.0F;
            float b = (float) (color & 255) / 255.0F;

            poseStack.pushPose();

            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0F, -1.501F, 0.0F);

            if (bone.getName().contains("arm")) {
                poseStack.scale(1.1F, 1.1F, 1.1F);
            }

            if (info.dyeable()) {
                renderPart(partToRender, poseStack, buffer, info, light, r, g, b, false);
                renderPart(partToRender, poseStack, buffer, info, light, 1.0F, 1.0F, 1.0F, true);
            } else {
                renderPart(partToRender, poseStack, buffer, info, light, 1.0F, 1.0F, 1.0F, false);
            }

            poseStack.popPose();
        }
    }

    private static void renderPart(ModelPart part, PoseStack poseStack, MultiBufferSource buffer,
                                   ArmorDecorationItem.DecorationInfo info, int light,
                                   float r, float g, float b, boolean isOverlay) {

        ResourceLocation texture = ArmorDecorationResourceLocator.getTexture(info, isOverlay);
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));

        part.render(poseStack, vc, light, OverlayTexture.NO_OVERLAY, r, g, b, 1.0F);
    }

    private static ModelPart getPartForSpecificBone(ModelPart root, EquipmentSlot slot, String boneName) {
        try {
            return switch (boneName) {
                case "head" -> root.getChild("head");
                case "torso" -> root.getChild("body");
                case "right_arm" -> root.getChild("right_arm");
                case "left_arm" -> root.getChild("left_arm");
                case "right_leg" -> root.getChild("right_leg");
                case "left_leg" -> root.getChild("left_leg");
                default -> root;
            };
        } catch (Exception e) {
            return root;
        }
    }
}