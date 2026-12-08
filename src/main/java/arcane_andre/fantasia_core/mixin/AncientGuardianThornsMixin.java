package arcane_andre.fantasia_core.mixin;

import net.miauczel.legendary_monsters.config.ModConfig;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "net.miauczel.legendary_monsters.entity.ai.AncientGuardianHurtEvent", remap = false)
public class AncientGuardianThornsMixin {

    @Redirect(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
            remap = false)
    private static boolean fantasia$scaleDamage(Entity target, DamageSource source, float amount) {
        return target.hurt(source, (float) (amount * ModConfig.MOB_CONFIG.AncientGuardianDamageMultiplier.get()));
    }
}
