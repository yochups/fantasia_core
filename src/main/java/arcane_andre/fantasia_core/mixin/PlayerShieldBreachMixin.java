package arcane_andre.fantasia_core.mixin;

import arcane_andre.fantasia_core.event.ShieldCombatEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Player.class)
public class PlayerShieldBreachMixin {

    @Redirect(method = "blockUsingShield", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;canDisableShield(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)Z", remap = false))
    private boolean fantasia$axeBreak(ItemStack weapon, ItemStack shield,
                                       LivingEntity defender, LivingEntity attacker) {
        if ((Object) this instanceof ServerPlayer player && ShieldCombatEvents.isShield(shield)) {
            return ShieldCombatEvents.shouldBreakWithAxe(player, shield);
        }
        return weapon.canDisableShield(shield, defender, attacker);
    }
}
