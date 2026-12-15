package arcane_andre.fantasia_core.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.qendolin.betterclouds.clouds.shaders.Uniform", remap = false)
public interface BetterCloudsUniformAccessor {

    @Accessor("name")
    String fantasia$getName();
}
