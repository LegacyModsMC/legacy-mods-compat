package legacybridge.facade;

import legacybridge.facade.backend.Backend;
import legacybridge.v1122.net.minecraftforge.fml.common.network.FMLEmbeddedChannel;
import legacybridge.v1122.net.minecraftforge.fml.common.network.FMLIndexedMessageToMessageCodec;
import legacybridge.v1122.net.minecraftforge.fml.common.network.FMLOutboundHandler;
import legacybridge.v1122.net.minecraftforge.fml.common.network.NetworkRegistry;
import legacybridge.v1122.net.minecraftforge.fml.relauncher.Side;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/** A 1.12.2 newChannel pipeline (IC2 Classic's shape: indexed codec + inbound handler) carries a message both ways. */
class FMLRawChannelTest {
    public static class Msg { int value; public Msg() {} Msg(int v) { value = v; } }

    @io.netty.channel.ChannelHandler.Sharable
    static class Codec extends FMLIndexedMessageToMessageCodec {
        Codec() { addDiscriminator(3, Msg.class); }
        @Override public void encodeInto(io.netty.channel.ChannelHandlerContext c, Object m, io.netty.buffer.ByteBuf b) { b.writeInt(((Msg) m).value); }
        @Override public void decodeInto(io.netty.channel.ChannelHandlerContext c, io.netty.buffer.ByteBuf b, Object m) { ((Msg) m).value = b.readInt(); }
    }

    static final java.util.List<String> got = new java.util.ArrayList<>();

    @io.netty.channel.ChannelHandler.Sharable
    static class Handler extends io.netty.channel.SimpleChannelInboundHandler<Msg> {
        @Override protected void channelRead0(io.netty.channel.ChannelHandlerContext ctx, Msg m) {
            got.add((ctx.channel().attr(NetworkRegistry.CHANNEL_SOURCE).get() == Side.CLIENT ? "client:" : "server:") + m.value);
        }
    }

    @AfterEach void reset() { Backend.Holder.reset(); NetworkRegistry.INSTANCE.resetForTests(); got.clear(); }

    @Test
    void aJoiningPlayerIsAnnouncedToEachChannelsServerSide() {
        var player = new legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP() {};
        java.util.List<Object> seen = new java.util.ArrayList<>();
        NetworkRegistry.INSTANCE.newChannel("test_join", new io.netty.channel.ChannelHandler[]{new io.netty.channel.ChannelInboundHandlerAdapter() {
            @Override public boolean isSharable() { return true; }
            @Override public void userEventTriggered(io.netty.channel.ChannelHandlerContext ctx, Object event) {
                var to = (legacybridge.v1122.net.minecraftforge.fml.common.network.handshake.NetworkDispatcher) ctx.channel().attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).get();
                seen.add(((legacybridge.v1122.net.minecraft.network.NetHandlerPlayServer) to.getNetHandler()).field_147369_b);
            }
        }});
        NetworkRegistry.INSTANCE.legacyBridgeHandshake(player);
        assertEquals(java.util.List.of(player), seen); // the server side alone
    }

    @Test
    void messagesTravelBothWays() {
        var player = new legacybridge.facade.world.BridgedPlayer(null, "p", java.util.UUID.randomUUID());
        java.util.List<java.util.UUID> to = new java.util.ArrayList<>();
        Backend.Holder.install(new Backend() {
            @Override public boolean isPhysicalClient() { return true; }
            @Override public boolean isServerThread() { return false; }
            @Override public java.nio.file.Path configDir() { return java.nio.file.Path.of("."); }
            @Override public void sendToServer(String channel, byte[] data) { NetworkRegistry.INSTANCE.channels().get(channel).legacyBridgeReceive(data, player); }
            @Override public void sendToClients(String channel, byte[] data, java.util.UUID p) { to.add(p); NetworkRegistry.INSTANCE.channels().get(channel).legacyBridgeReceive(data, null); }
        });
        java.util.EnumMap<Side, FMLEmbeddedChannel> ch = NetworkRegistry.INSTANCE.newChannel("test_raw", new io.netty.channel.ChannelHandler[]{new Codec(), new Handler()});
        var client = ch.get(Side.CLIENT);
        client.attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.TOSERVER);
        client.writeOutbound(new Msg(7));
        var server = ch.get(Side.SERVER);
        server.attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.PLAYER);
        server.attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(player);
        server.writeOutbound(new Msg(9));
        assertEquals(java.util.List.of("server:7", "client:9"), got);
        assertSame(player.legacyBridgeId(), to.get(0));
    }
}
