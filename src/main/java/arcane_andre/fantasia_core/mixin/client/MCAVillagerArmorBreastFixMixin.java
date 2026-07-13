package arcane_andre.fantasia_core.mixin.client;

import forge.net.mca.client.model.VillagerEntityModelMCA;
import forge.net.mca.client.model.CommonVillagerModel;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.HumanoidModel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = VillagerEntityModelMCA.class, remap = false)
public abstract class MCAVillagerArmorBreastFixMixin {

    @Shadow @Final public ModelPart breastsWear;

    @Unique
    private static final TagKey<Item> FANTASIA$BREAST_CHEST_WHITELIST = TagKey.create(
            Registries.ITEM, ResourceLocation.fromNamespaceAndPath("fantasia_core", "allow_breasts_chest")
    );

    @Unique
    private static final TagKey<Item> FANTASIA$BREAST_LEGS_BLACKLIST = TagKey.create(
            Registries.ITEM, ResourceLocation.fromNamespaceAndPath("fantasia_core", "hide_breasts_legs")
    );

    @Unique private boolean fantasiaCore$shouldHideBreasts = false;

    @Inject(
            method = "m_6973_(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V",
            at = @At("TAIL")
    )
    private void checkVillagerArmorTags(LivingEntity villager, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {

        if ((Object) this instanceof CommonVillagerModel<?> mcaModel) {
            ItemStack chestArmor = villager.getItemBySlot(EquipmentSlot.CHEST);
            ItemStack legsArmor = villager.getItemBySlot(EquipmentSlot.LEGS);

            boolean chestAllows = chestArmor.isEmpty() || chestArmor.is(FANTASIA$BREAST_CHEST_WHITELIST);
            boolean legsBlocks = !legsArmor.isEmpty() && legsArmor.is(FANTASIA$BREAST_LEGS_BLACKLIST);

            this.fantasiaCore$shouldHideBreasts = !chestAllows || legsBlocks;

            if (this.fantasiaCore$shouldHideBreasts) {
                if (this.breastsWear != null) this.breastsWear.visible = false;

                if (mcaModel.getBreastPart() != null) mcaModel.getBreastPart().visible = false;
                if (mcaModel.getBreastParts() != null) {
                    for (ModelPart part : mcaModel.getBreastParts()) {
                        if (part != null) part.visible = false;
                    }
                }
            }
        }
    }

    /**
     * @author MrArcaneAndre
     * @reason Propagates the visibility state from the base model to the armor render layers
     */
    @Inject(method = "copyVisibility", at = @At("TAIL"))
    private void fixLayerCopyVisibility(HumanoidModel<?> model, CallbackInfo ci) {
        if ((Object) this instanceof CommonVillagerModel<?> currentLayerModel) {
            if (this.fantasiaCore$shouldHideBreasts) {
                if (this.breastsWear != null) {
                    this.breastsWear.visible = false;
                }
                if (currentLayerModel.getBreastPart() != null) {
                    currentLayerModel.getBreastPart().visible = false;
                }
                if (currentLayerModel.getBreastParts() != null) {
                    for (ModelPart part : currentLayerModel.getBreastParts()) {
                        if (part != null) {
                            part.visible = false;
                        }
                    }
                }
            }
        }
    }
}