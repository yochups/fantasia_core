package arcane_andre.fantasia_core.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.kingsandmonsters.tribute.TributeManager", remap = false)
public class KingsAndMonstersTributeMixin {

    @Unique private static boolean fantasia$chestFavor;

    @Shadow
    public static void addFavorQuietly(ServerLevel level, ServerPlayer player, int amount) {
        throw new AssertionError();
    }

    @Redirect(method = "recordTributeChestLooted(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;I)Z",
            at = @At(value = "INVOKE", target = "Lcom/kingsandmonsters/tribute/TributeManager;addFavor(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;I)V"),
            remap = false)
    private static void fantasia$quietChestFavor(ServerLevel level, ServerPlayer player, int amount) {
        fantasia$chestFavor = true;
        try {
            addFavorQuietly(level, player, amount);
        } finally {
            fantasia$chestFavor = false;
        }
    }

    @Redirect(method = "changeFavor", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;m_5661_(Lnet/minecraft/network/chat/Component;Z)V"),
            remap = false)
    private static void fantasia$hideChestFavorMessage(ServerPlayer player, Component message, boolean actionBar) {
        if (!fantasia$chestFavor) {
            player.sendSystemMessage(message, actionBar);
        }
    }
}
