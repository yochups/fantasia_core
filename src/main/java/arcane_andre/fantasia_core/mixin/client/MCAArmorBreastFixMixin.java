package arcane_andre.fantasia_core.mixin.client;

import forge.net.mca.client.model.PlayerEntityExtendedModel;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerEntityExtendedModel.class, remap = false)
public abstract class MCAArmorBreastFixMixin {

    @Shadow public ModelPart breasts;
    @Shadow public ModelPart breastsWear;

    @Unique
    private static final TagKey<Item> FANTASIA$BREAST_CHEST_WHITELIST = TagKey.create(
            Registries.ITEM, ResourceLocation.fromNamespaceAndPath("fantasia_core", "allow_breasts_chest")
    );

    @Unique
    private static final TagKey<Item> FANTASIA$BREAST_LEGS_BLACKLIST = TagKey.create(
            Registries.ITEM, ResourceLocation.fromNamespaceAndPath("fantasia_core", "hide_breasts_legs")
    );

    /**
     * @author MrArcaneAndre
     * @reason Dynamic visibility correction for MCA player model layers based on armor item tags
     */
    @Inject(method = "m_6973_", at = @At("TAIL"))
    private void checkPlayerArmorTags(LivingEntity villager, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
        ItemStack chestArmor = villager.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack legsArmor = villager.getItemBySlot(EquipmentSlot.LEGS);

        // Usando as constantes estáticas otimizadas
        boolean chestAllows = chestArmor.isEmpty() || chestArmor.is(FANTASIA$BREAST_CHEST_WHITELIST);
        boolean legsBlocks = !legsArmor.isEmpty() && legsArmor.is(FANTASIA$BREAST_LEGS_BLACKLIST);

        if (!chestAllows || legsBlocks) {
            if (this.breasts != null) this.breasts.visible = false;
            if (this.breastsWear != null) this.breastsWear.visible = false;
        }
    }
}