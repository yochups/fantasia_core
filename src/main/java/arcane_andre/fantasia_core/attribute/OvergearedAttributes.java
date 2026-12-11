package arcane_andre.fantasia_core.attribute;

import arcane_andre.fantasia_core.FantasiaCore;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class OvergearedAttributes {

    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, FantasiaCore.MOD_ID);
    public static final RegistryObject<Attribute> SMITHING_EFFICIENCY = ATTRIBUTES.register("smithing_efficiency",
            () -> new RangedAttribute("attribute.name.fantasia_core.smithing_efficiency", 0.0, 0.0, 0.75).setSyncable(true));
    public static final RegistryObject<Attribute> FORGING_PRECISION = ATTRIBUTES.register("forging_precision",
            () -> new RangedAttribute("attribute.name.fantasia_core.forging_precision", 0.0, 0.0, 1.0).setSyncable(true));
    public static final RegistryObject<Attribute> KNAPPING_EFFICIENCY = ATTRIBUTES.register("knapping_efficiency",
            () -> new RangedAttribute("attribute.name.fantasia_core.knapping_efficiency", 0.0, 0.0, 3.0).setSyncable(true));

    public static void addToPlayers(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, SMITHING_EFFICIENCY.get());
        event.add(EntityType.PLAYER, FORGING_PRECISION.get());
        event.add(EntityType.PLAYER, KNAPPING_EFFICIENCY.get());
    }

    public static int requiredHits(Player player, int original) {
        if (player == null || original <= 0) {
            return original;
        }
        return Math.max(1, (int) Math.ceil(original * (1.0 - player.getAttributeValue(SMITHING_EFFICIENCY.get()))));
    }
}
