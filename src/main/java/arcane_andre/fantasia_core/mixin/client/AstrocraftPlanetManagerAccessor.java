package arcane_andre.fantasia_core.mixin.client;

import mod.lwhrvw.astrocraft.planets.Body;
import mod.lwhrvw.astrocraft.planets.StarBody;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "mod.lwhrvw.astrocraft.planets.PlanetManager", remap = false)
public interface AstrocraftPlanetManagerAccessor {

    @Accessor("sun")
    static StarBody fantasia$getSun() {
        throw new AssertionError();
    }

    @Accessor("obsMount")
    static Body fantasia$getObserver() {
        throw new AssertionError();
    }
}
