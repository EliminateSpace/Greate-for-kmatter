package electrolyte.greate.network;

import electrolyte.greate.Greate;
import electrolyte.greate.network.client.ClientStructureHighlight;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public final class GreateNetwork {

    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            Greate.id("main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);
    private static int nextMessageId = 0;

    private GreateNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(nextMessageId++, HighlightBlockPacket.class,
                HighlightBlockPacket::encode, HighlightBlockPacket::decode, HighlightBlockPacket::handle);
    }

    public static void sendHighlight(ServerPlayer player, BlockPos pos, ResourceKey<Level> dimension, long expireAt) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new HighlightBlockPacket(pos, dimension, expireAt));
    }

    public record HighlightBlockPacket(BlockPos pos, ResourceKey<Level> dimension, long expireAt) {

        public static void encode(HighlightBlockPacket packet, FriendlyByteBuf buf) {
            buf.writeBlockPos(packet.pos());
            buf.writeResourceKey(packet.dimension());
            buf.writeVarLong(packet.expireAt());
        }

        public static HighlightBlockPacket decode(FriendlyByteBuf buf) {
            return new HighlightBlockPacket(
                    buf.readBlockPos(),
                    buf.readResourceKey(Registries.DIMENSION),
                    buf.readVarLong());
        }

        public static void handle(HighlightBlockPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientStructureHighlight.highlight(packet.pos(), packet.dimension(), packet.expireAt())));
            context.setPacketHandled(true);
        }
    }
}
