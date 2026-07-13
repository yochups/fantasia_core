package arcane_andre.fantasia_core.attribute;

import arcane_andre.fantasia_core.FantasiaCore;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class FantasiaAttributes {

    public static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(ForgeRegistries.ATTRIBUTES, FantasiaCore.MOD_ID);

    public static final RegistryObject<Attribute> STRENGTH = ATTRIBUTES.register("strength",
            () -> new RangedAttribute("attribute.name.fantasia_core.strength", 0.0, 0.0, 100.0));

    public static final RegistryObject<Attribute> DEXTERITY = ATTRIBUTES.register("dexterity",
            () -> new RangedAttribute("attribute.name.fantasia_core.dexterity", 0.0, 0.0, 100.0));

    public static final RegistryObject<Attribute> CONSTITUTION = ATTRIBUTES.register("constitution",
            () -> new RangedAttribute("attribute.name.fantasia_core.constitution", 0.0, 0.0, 100.0));

    public static final RegistryObject<Attribute> INTELLIGENCE = ATTRIBUTES.register("intelligence",
            () -> new RangedAttribute("attribute.name.fantasia_core.intelligence", 0.0, 0.0, 100.0));

    public static final RegistryObject<Attribute> FAITH = ATTRIBUTES.register("faith",
            () -> new RangedAttribute("attribute.name.fantasia_core.faith", 0.0, 0.0, 100.0));

    public static final RegistryObject<Attribute> ARCANE = ATTRIBUTES.register("arcane",
            () -> new RangedAttribute("attribute.name.fantasia_core.arcane", 0.0, 0.0, 100.0));

    public static final RegistryObject<Attribute> WISDOM = ATTRIBUTES.register("wisdom",
            () -> new RangedAttribute("attribute.name.fantasia_core.wisdom", 0.0, 0.0, 100.0));

    // public static final RegistryObject<Attribute> DETERMINATION = ATTRIBUTES.register("determination",
    //        () -> new RangedAttribute("attribute.name.fantasia_core.determination", 0.0, 0.0, 100.0));

    public static void register(IEventBus eventBus) {
        ATTRIBUTES.register(eventBus);
    }
}