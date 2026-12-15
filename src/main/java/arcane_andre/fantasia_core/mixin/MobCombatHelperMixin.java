package arcane_andre.fantasia_core.mixin;

import me.Thelnfamous1.bettermobcombat.logic.MobCombatHelper;
import net.bettercombat.api.AttackHand;
import net.bettercombat.api.WeaponAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.function.BiConsumer;

@Mixin(value = MobCombatHelper.class, remap = false)
public class MobCombatHelperMixin {

    @Inject(method = "processAttack", at = @At("HEAD"), cancellable = true)
    private static void fantasia$stopDeadMobAttack(Level level, Mob mob, int combo,
                                                    List<Entity> targets, BiConsumer<Mob, Entity> applicator,
                                                    CallbackInfo ci) {
        if (!mob.isAlive()) {
            ci.cancel();
        }
    }

    @Inject(method = "lambda$processAttack$0", at = @At("HEAD"), cancellable = true)
    private static void fantasia$stopQueuedDeadMobAttack(Mob mob, int combo, WeaponAttributes attributes,
                                                          WeaponAttributes.Attack attack, AttackHand hand, Level level,
                                                          List<Entity> targets, BiConsumer<Mob, Entity> applicator,
                                                          CallbackInfo ci) {
        if (!mob.isAlive()) {
            ci.cancel();
        }
    }
}
