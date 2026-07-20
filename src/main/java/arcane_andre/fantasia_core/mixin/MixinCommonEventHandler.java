package arcane_andre.fantasia_core.mixin;

import com.oblivioussp.spartanweaponry.api.WeaponMaterial;
import com.oblivioussp.spartanweaponry.api.trait.IMeleeTraitCallback;
import com.oblivioussp.spartanweaponry.api.trait.WeaponTrait;
import com.oblivioussp.spartanweaponry.event.CommonEventHandler;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Set;

@Mixin(value = CommonEventHandler.class, remap = false)
public class MixinCommonEventHandler {

    private static final Set<String> KUBEJS_HANDLED_TRAITS = Set.of(
            "extra_damage_backstab",
            "extra_damage_chest",
            "extra_damage_helmet",
            "extra_damage_unarmoured",
            "extra_damage_riding",
            "extra_damage_undead",
            "damage_absorb",
            "nausea",
            "armour_piercing",
            "shield_breach",
            "decapitate",
            "hammer_slam",
            "knockback",
            "block_melee"
    );

    @Redirect(
            method = "onLivingHurt",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/oblivioussp/spartanweaponry/api/trait/IMeleeTraitCallback;modifyDamageDealt(Lcom/oblivioussp/spartanweaponry/api/WeaponMaterial;FLnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)F"
            )
    )
    private static float redirectModifyDamageDealt(IMeleeTraitCallback instance, WeaponMaterial material, float baseDamage, DamageSource source, LivingEntity attacker, LivingEntity victim) {
        if (instance instanceof WeaponTrait trait) {
            if (KUBEJS_HANDLED_TRAITS.contains(trait.getType())) {

                return baseDamage;
            }
        }
        return instance.modifyDamageDealt(material, baseDamage, source, attacker, victim);
    }

    @Redirect(
            method = "onLivingHurt",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/oblivioussp/spartanweaponry/api/trait/IMeleeTraitCallback;modifyDamageTaken(Lcom/oblivioussp/spartanweaponry/api/WeaponMaterial;FLnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)F"
            )
    )
    private static float redirectModifyDamageTaken(IMeleeTraitCallback instance, WeaponMaterial material, float baseDamage, DamageSource source, LivingEntity attacker, LivingEntity victim) {
        if (instance instanceof WeaponTrait trait) {
            if (KUBEJS_HANDLED_TRAITS.contains(trait.getType())) {
                return baseDamage;
            }
        }
        return instance.modifyDamageTaken(material, baseDamage, source, attacker, victim);
    }
}