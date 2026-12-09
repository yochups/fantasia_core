package arcane_andre.fantasia_core.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.kingsandmonsters.tribute.StructureDiscoveryManager", remap = false)
public class KingsAndMonstersStructureTitleMixin {

    @Redirect(method = "checkPlayers(Lnet/minecraft/server/MinecraftServer;)V",
            at = @At(value = "INVOKE",
                    target = "Lcom/kingsandmonsters/network/ModNetwork;sendToPlayer(Lnet/minecraft/server/level/ServerPlayer;Ljava/lang/Object;)V"),
            remap = false)
    private static void fantasia$hideStructureTitle(ServerPlayer player, Object payload) {
    }
}
