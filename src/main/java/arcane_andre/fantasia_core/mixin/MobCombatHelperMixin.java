package arcane_andre.fantasia_core.mixin;

import me.Thelnfamous1.bettermobcombat.logic.MobCombatHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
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

    @ModifyArg(method = "processAttack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/MinecraftServer;execute(Ljava/lang/Runnable;)V"))
    private static Runnable fantasia$stopQueuedDeadMobAttack(Runnable attack, Level level, Mob mob, int combo,
                                                              List<Entity> targets, BiConsumer<Mob, Entity> applicator) {
        return () -> {
            if (mob.isAlive()) {
                attack.run();
            }
        };
    }
}
