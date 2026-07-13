package arcane_andre.fantasia_core.client.layer;

import arcane_andre.fantasia_core.client.renderer.ArmorDecorationRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class ArmorDecorationGeoLayer<T extends LivingEntity & GeoAnimatable> extends GeoRenderLayer<T> {

    public ArmorDecorationGeoLayer(GeoRenderer<T> entityRenderer) {
        super(entityRenderer);
    }

    @Override
    public void renderForBone(PoseStack poseStack, T animatable, GeoBone bone, RenderType renderType,
                              MultiBufferSource bufferSource, VertexConsumer buffer,
                              float partialTick, int packedLight, int packedOverlay) {

        EquipmentSlot slot = getSlotForBone(bone.getName());
        if (slot == null) return;

        ItemStack stack = animatable.getItemBySlot(slot);
        if (stack.isEmpty() || !stack.hasTag()) return;

        ArmorDecorationRenderer.renderDecorations(animatable, stack, slot, bone, poseStack, bufferSource, packedLight);
    }

    private EquipmentSlot getSlotForBone(String name) {
        return switch (name) {
            case "head" -> EquipmentSlot.HEAD;
            case "torso" -> EquipmentSlot.CHEST;
            case "right_arm", "left_arm" -> EquipmentSlot.CHEST;
            case "right_leg", "left_leg" -> EquipmentSlot.LEGS;
            default -> null;
        };
    }
}