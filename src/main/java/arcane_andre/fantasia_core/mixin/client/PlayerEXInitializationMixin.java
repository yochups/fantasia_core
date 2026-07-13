package arcane_andre.fantasia_core.mixin.client;

import arcane_andre.fantasia_core.FantasiaCore;
import com.bibireden.playerex.api.attribute.PlayerEXAttributes;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.util.LinkedHashSet;
import java.util.Set;


@Mixin(targets = "net.minecraft.client.Minecraft", remap = true)
public class PlayerEXInitializationMixin {

    @Inject(method = "run", at = @At("HEAD"))
    private void modifyPrimaryAttributesOnGameStart(CallbackInfo ci) {
        try {

            Set<ResourceLocation> customAttributes = new LinkedHashSet<>();
            customAttributes.add(ResourceLocation.fromNamespaceAndPath("fantasia_core", "strength"));
            customAttributes.add(ResourceLocation.fromNamespaceAndPath("fantasia_core", "dexterity"));
            customAttributes.add(ResourceLocation.fromNamespaceAndPath("fantasia_core", "constitution"));
            customAttributes.add(ResourceLocation.fromNamespaceAndPath("fantasia_core", "intelligence"));
            customAttributes.add(ResourceLocation.fromNamespaceAndPath("fantasia_core", "arcane"));
            customAttributes.add(ResourceLocation.fromNamespaceAndPath("fantasia_core", "faith"));
            customAttributes.add(ResourceLocation.fromNamespaceAndPath("fantasia_core", "wisdom"));

            // customAttributes.add(ResourceLocation.fromNamespaceAndPath("playerex", "focus"));
            // customAttributes.add(ResourceLocation.fromNamespaceAndPath("fantasia_core", "determination"));

            Field field = PlayerEXAttributes.class.getDeclaredField("PRIMARY_ATTRIBUTE_IDS");

            Field unsafeField = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
            unsafeField.setAccessible(true);
            sun.misc.Unsafe unsafe = (sun.misc.Unsafe) unsafeField.get(null);

            Object staticFieldBase = unsafe.staticFieldBase(field);
            long staticFieldOffset = unsafe.staticFieldOffset(field);
            unsafe.putObject(staticFieldBase, staticFieldOffset, customAttributes);

        } catch (Exception e) {
            FantasiaCore.LOGGER.error("[FANTASIA] Critical error trying to modify primary attribute IDs in global Client Mixin:", e);
        }
    }
}