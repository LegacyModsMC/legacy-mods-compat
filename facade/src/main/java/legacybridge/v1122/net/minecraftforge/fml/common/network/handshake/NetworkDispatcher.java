package legacybridge.v1122.net.minecraftforge.fml.common.network.handshake;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import legacybridge.facade.Stub;

public class NetworkDispatcher extends io.netty.channel.SimpleChannelInboundHandler<legacybridge.v1122.net.minecraft.network.Packet> implements io.netty.channel.ChannelOutboundHandler {
    protected void channelRead0(ChannelHandlerContext p0, legacybridge.v1122.net.minecraft.network.Packet p1) {
        Stub.hit("NetworkDispatcher.channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/Packet;)V");
    }
    public legacybridge.v1122.net.minecraft.network.INetHandler getNetHandler() {
        return player == null ? null : legacybridge.v1122.net.minecraft.network.NetHandlerPlayServer.legacyBridgeFor(player);
    }
    /** to the player this connection is for */
    public void sendProxy(legacybridge.v1122.net.minecraftforge.fml.common.network.internal.FMLProxyPacket p0) { if (player instanceof legacybridge.facade.world.BridgedPlayer bp) legacybridge.facade.backend.Backend.Holder.get().sendToClients(p0.channel(), p0.legacyBridgeBytes(), bp.legacyBridgeId()); }
    public void bind(ChannelHandlerContext p0, java.net.SocketAddress p1, ChannelPromise p2) {
        Stub.hit("NetworkDispatcher.bind(Lio/netty/channel/ChannelHandlerContext;Ljava/net/SocketAddress;Lio/netty/channel/ChannelPromise;)V");
    }
    public void connect(ChannelHandlerContext p0, java.net.SocketAddress p1, java.net.SocketAddress p2, ChannelPromise p3) {
        Stub.hit("NetworkDispatcher.connect(Lio/netty/channel/ChannelHandlerContext;Ljava/net/SocketAddress;Ljava/net/SocketAddress;Lio/netty/channel/ChannelPromise;)V");
    }
    public void disconnect(ChannelHandlerContext p0, ChannelPromise p1) {
        Stub.hit("NetworkDispatcher.disconnect(Lio/netty/channel/ChannelHandlerContext;Lio/netty/channel/ChannelPromise;)V");
    }
    public void close(ChannelHandlerContext p0, ChannelPromise p1) {
        Stub.hit("NetworkDispatcher.close(Lio/netty/channel/ChannelHandlerContext;Lio/netty/channel/ChannelPromise;)V");
    }
    public void deregister(ChannelHandlerContext p0, ChannelPromise p1) {
        Stub.hit("NetworkDispatcher.deregister(Lio/netty/channel/ChannelHandlerContext;Lio/netty/channel/ChannelPromise;)V");
    }
    public void read(ChannelHandlerContext p0) {
        Stub.hit("NetworkDispatcher.read(Lio/netty/channel/ChannelHandlerContext;)V");
    }
    public void write(ChannelHandlerContext p0, Object p1, ChannelPromise p2) {
        Stub.hit("NetworkDispatcher.write(Lio/netty/channel/ChannelHandlerContext;Ljava/lang/Object;Lio/netty/channel/ChannelPromise;)V");
    }
    public void flush(ChannelHandlerContext p0) {
        Stub.hit("NetworkDispatcher.flush(Lio/netty/channel/ChannelHandlerContext;)V");
    }
    protected NetworkDispatcher() {}

    public enum ConnectionType {
        MODDED, BUKKIT, VANILLA;
    }
    public static io.netty.util.AttributeKey FML_DISPATCHER = io.netty.util.AttributeKey.valueOf("fml:dispatcher");
    private legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP player;
    public static NetworkDispatcher legacyBridgeFor(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP player) { var d = new NetworkDispatcher(); d.player = player; return d; }
}
