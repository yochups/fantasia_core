package arcane_andre.fantasia_core.network;

import arcane_andre.fantasia_core.FantasiaCore;
import arcane_andre.fantasia_core.client.event.AutoHudCombatEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public class CombatNetwork {

    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(FantasiaCore.MOD_ID, "combat"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    public static void register() {
        CHANNEL.registerMessage(0, Targeted.class, Targeted::encode, Targeted::decode, Targeted::handle);
    }

    public static void sendTargeted(ServerPlayer player, boolean targeted) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Targeted(targeted));
    }

    private record Targeted(boolean targeted) {

        private void encode(FriendlyByteBuf buffer) {
            buffer.writeBoolean(targeted);
        }

        private static Targeted decode(FriendlyByteBuf buffer) {
            return new Targeted(buffer.readBoolean());
        }

        private static void handle(Targeted packet, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> AutoHudCombatEvents.setTargeted(packet.targeted)));
            context.get().setPacketHandled(true);
        }
    }
}
