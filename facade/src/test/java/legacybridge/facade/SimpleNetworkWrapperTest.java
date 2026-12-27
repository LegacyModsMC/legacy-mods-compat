package legacybridge.facade;

import legacybridge.facade.backend.Backend;
import legacybridge.v1122.net.minecraftforge.fml.common.network.NetworkRegistry;
import legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import legacybridge.v1122.net.minecraftforge.fml.relauncher.Side;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** A 1.12.2 SimpleNetworkWrapper message travels: client -> server handler, whose reply comes back to the client handler. */
class SimpleNetworkWrapperTest {
    public static class Ping implements IMessage {
        int value;
        public Ping() {}
        Ping(int v) { value = v; }
        @Override public void fromBytes(io.netty.buffer.ByteBuf buf) { value = buf.readInt(); }
        @Override public void toBytes(io.netty.buffer.ByteBuf buf) { buf.writeInt(value); }
    }

    static int clientGot = -1;
    static Side serverSide;

    public static class OnServer implements IMessageHandler<Ping, Ping> {
        @Override public Ping onMessage(Ping m, MessageContext ctx) { serverSide = ctx.side; return new Ping(m.value * 2); }
    }
    public static class OnClient implements IMessageHandler<Ping, IMessage> {
        @Override public IMessage onMessage(Ping m, MessageContext ctx) { clientGot = m.value; return null; }
    }

    @AfterEach void reset() { Backend.Holder.reset(); NetworkRegistry.INSTANCE.resetForTests(); }

    @Test
    void messageAndReplyTravel() {
        var player = new legacybridge.facade.world.BridgedPlayer(null, "p", java.util.UUID.randomUUID());
        Backend.Holder.install(new Backend() {
            @Override public boolean isPhysicalClient() { return true; }
            @Override public boolean isServerThread() { return false; }
            @Override public java.nio.file.Path configDir() { return java.nio.file.Path.of("."); }
            // loopback: a packet to the server arrives from the player; one to the player arrives at the client
            @Override public void sendToServer(String channel, byte[] data) { NetworkRegistry.INSTANCE.channels().get(channel).legacyBridgeReceive(data, player); }
            @Override public void sendToClients(String channel, byte[] data, java.util.UUID p) { NetworkRegistry.INSTANCE.channels().get(channel).legacyBridgeReceive(data, null); }
        });
        var net = NetworkRegistry.INSTANCE.newSimpleChannel("test_ping");
        net.registerMessage(OnServer.class, Ping.class, 0, Side.SERVER);
        net.registerMessage(OnClient.class, Ping.class, 0, Side.CLIENT);
        net.sendToServer(new Ping(21));
        assertEquals(Side.SERVER, serverSide);
        assertEquals(42, clientGot);
    }
}
