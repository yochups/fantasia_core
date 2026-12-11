package arcane_andre.fantasia_core.network;

import arcane_andre.fantasia_core.FantasiaCore;
import arcane_andre.fantasia_core.client.event.AutoHudCombatEvents;
import arcane_andre.fantasia_core.client.event.ScreenShakeEvents;
import arcane_andre.fantasia_core.event.ParryEvents;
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

    private static final String VERSION = "2";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(FantasiaCore.MOD_ID, "combat"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    public static void register() {
        CHANNEL.registerMessage(0, Targeted.class, Targeted::encode, Targeted::decode, Targeted::handle);
        CHANNEL.registerMessage(1, Shake.class, Shake::encode, Shake::decode, Shake::handle);
        CHANNEL.registerMessage(2, ParryCapacity.class, ParryCapacity::encode, ParryCapacity::decode, ParryCapacity::handle);
    }

    public static void sendTargeted(ServerPlayer player, boolean targeted) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Targeted(targeted));
    }

    public static void sendShake(ServerPlayer player, float strength, int duration) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Shake(strength, duration));
    }

    public static void sendParryCapacity(ServerPlayer player, float fraction) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ParryCapacity(fraction));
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

    private record Shake(float strength, int duration) {

        private void encode(FriendlyByteBuf buffer) {
            buffer.writeFloat(strength);
            buffer.writeVarInt(duration);
        }

        private static Shake decode(FriendlyByteBuf buffer) {
            return new Shake(buffer.readFloat(), buffer.readVarInt());
        }

        private static void handle(Shake packet, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ScreenShakeEvents.start(packet.strength, packet.duration)));
            context.get().setPacketHandled(true);
        }
    }

    private record ParryCapacity(float fraction) {

        private void encode(FriendlyByteBuf buffer) {
            buffer.writeFloat(fraction);
        }

        private static ParryCapacity decode(FriendlyByteBuf buffer) {
            return new ParryCapacity(buffer.readFloat());
        }

        private static void handle(ParryCapacity packet, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> ParryEvents.setClientCapacity(packet.fraction));
            context.get().setPacketHandled(true);
        }
    }
}
