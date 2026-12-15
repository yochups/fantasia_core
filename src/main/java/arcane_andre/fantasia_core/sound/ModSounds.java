package arcane_andre.fantasia_core.sound;

import arcane_andre.fantasia_core.FantasiaCore;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, FantasiaCore.MOD_ID);

    public static final RegistryObject<SoundEvent> STAGGER = SOUNDS.register("stagger", () ->
            SoundEvent.createVariableRangeEvent(new ResourceLocation(FantasiaCore.MOD_ID, "stagger")));
    public static final RegistryObject<SoundEvent> DASH = SOUNDS.register("dash", () ->
            SoundEvent.createVariableRangeEvent(new ResourceLocation(FantasiaCore.MOD_ID, "dash")));
    public static final RegistryObject<SoundEvent> ROLL = SOUNDS.register("roll", () ->
            SoundEvent.createVariableRangeEvent(new ResourceLocation(FantasiaCore.MOD_ID, "roll")));
}
