package arcane_andre.fantasia_core.mixin;

import com.bibireden.playerex.factory.RefundFactory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import arcane_andre.fantasia_core.FantasiaCore;

import java.util.function.Consumer;
import java.lang.reflect.Proxy;
import java.lang.reflect.Method;
import java.util.Set;

@Mixin(value = RefundFactory.class, remap = false)
public class RefundFactoryMixin {

    /**
     * @author MrArcaneAndre
     * @reason Allows the refund loop to process FantasiaCore attributes
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Overwrite
    public final void forEach(Consumer registryConsumer) {
        try {
            Class<?> kotlinFunction2Class = Class.forName("kotlin.jvm.functions.Function2");

            Set<String> refundableAttributes = Set.of(
                    "strength", "dexterity", "constitution", "intelligence", "arcane", "faith", "wisdom"
            );

            for (Attribute attribute : BuiltInRegistries.ATTRIBUTE) {
                ResourceLocation attributeId = BuiltInRegistries.ATTRIBUTE.getKey(attribute);
                if (attributeId == null) continue;

                if (!"fantasia_core".equals(attributeId.getNamespace()) || !refundableAttributes.contains(attributeId.getPath())) {
                    continue;
                }

                Object kotlinLambdaProxy = Proxy.newProxyInstance(
                        RefundFactory.class.getClassLoader(),
                        new Class<?>[]{kotlinFunction2Class},
                        (proxy, method, args) -> {
                            if ("invoke".equals(method.getName()) && args.length == 2) {
                                Object playerDataComponent = args[0];

                                Method attributeGetMethod = playerDataComponent.getClass().getMethod("get", Attribute.class);
                                Object rawAttributeValue = attributeGetMethod.invoke(playerDataComponent, attribute);

                                if (rawAttributeValue instanceof Number numberValue) {
                                    return numberValue.doubleValue();
                                }
                                return 0.0;
                            }
                            return null;
                        }
                );

                registryConsumer.accept(kotlinLambdaProxy);
            }

        } catch (Exception e) {
            FantasiaCore.LOGGER.error("[FANTASIA] Critical reflection error while injecting attributes into PlayerEX RefundFactory:", e);
        }
    }
}