// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.network;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class NetworkManager extends io.netty.channel.SimpleChannelInboundHandler<legacybridge.v1122.net.minecraft.network.Packet> {
    public legacybridge.v1122.net.minecraft.network.EnumPacketDirection getDirection() {
        legacybridge.facade.Stub.hit("NetworkManager.getDirection()Lnet/minecraft/network/EnumPacketDirection;");
        return null;
    }
    public void channelActive(io.netty.channel.ChannelHandlerContext p0) {
        legacybridge.facade.Stub.hit("NetworkManager.channelActive(Lio/netty/channel/ChannelHandlerContext;)V");
    }
    public void channelInactive(io.netty.channel.ChannelHandlerContext p0) {
        legacybridge.facade.Stub.hit("NetworkManager.channelInactive(Lio/netty/channel/ChannelHandlerContext;)V");
    }
    public void exceptionCaught(io.netty.channel.ChannelHandlerContext p0, java.lang.Throwable p1) {
        legacybridge.facade.Stub.hit("NetworkManager.exceptionCaught(Lio/netty/channel/ChannelHandlerContext;Ljava/lang/Throwable;)V");
    }
    protected void channelRead0(io.netty.channel.ChannelHandlerContext p0, legacybridge.v1122.net.minecraft.network.Packet p1) {
        legacybridge.facade.Stub.hit("NetworkManager.channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/Packet;)V");
    }
    /** isChannelOpen */
    public boolean func_150724_d() { return channel != null && channel.isOpen(); }
    /** carries only what mods look up on it (NetworkDispatcher.FML_DISPATCHER); nothing is written to it */
    public io.netty.channel.Channel channel() { return channel; }
    protected NetworkManager() {}
    private io.netty.channel.Channel channel;
    /** The client's connection: its pipeline ends in "packet_handler", as 1.12.2's did (IC2 puts a handler of its own before it at each join). */
    public static NetworkManager legacyBridgeClient() {
        var m = new NetworkManager();
        m.channel = new io.netty.channel.embedded.EmbeddedChannel();
        m.channel.pipeline().addLast("packet_handler", m);
        return m;
    }
    /** The server's connection to one player. */
    public static NetworkManager legacyBridgeFor(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP player) {
        var m = new NetworkManager();
        m.channel = new io.netty.channel.embedded.EmbeddedChannel();
        m.channel.attr(legacybridge.v1122.net.minecraftforge.fml.common.network.handshake.NetworkDispatcher.FML_DISPATCHER).set(legacybridge.v1122.net.minecraftforge.fml.common.network.handshake.NetworkDispatcher.legacyBridgeFor(player));
        return m;
    }
    // ---- added by tools/stubgen --merge
    public NetworkManager(legacybridge.v1122.net.minecraft.network.EnumPacketDirection p0) {
    }
    // ---- added by tools/stubgen --merge
    public java.net.SocketAddress func_74430_c() {
        legacybridge.facade.Stub.hit("NetworkManager.func_74430_c()Ljava/net/SocketAddress;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.network.INetHandler func_150729_e() {
        return null; // getNetHandler. shortcut: the bridge has none on the client; callers only pass it on to getWorldThread
    }
    // the rest of a connection, for a mod's fake player to override: nothing goes through this one
    /** setConnectionState */ public void func_150723_a(legacybridge.v1122.net.minecraft.network.EnumConnectionState p0) {}
    /** setNetHandler */ public void func_150719_a(legacybridge.v1122.net.minecraft.network.INetHandler p0) {}
    /** sendPacket */ public void func_179290_a(legacybridge.v1122.net.minecraft.network.Packet p0) { legacybridge.facade.Stub.hit("NetworkManager.func_179290_a(Lnet/minecraft/network/Packet;)V"); }
    /** sendPacket */ public void func_179288_a(legacybridge.v1122.net.minecraft.network.Packet p0, io.netty.util.concurrent.GenericFutureListener p1, io.netty.util.concurrent.GenericFutureListener... p2) { func_179290_a(p0); }
    /** processReceivedPackets */ public void func_74428_b() {}
    /** isLocalChannel */ public boolean func_150731_c() { return false; }
    /** enableEncryption */ public void func_150727_a(javax.crypto.SecretKey p0) {}
    /** getExitMessage */ public legacybridge.v1122.net.minecraft.util.text.ITextComponent func_150730_f() { return null; }
    /** setCompressionThreshold */ public void func_179289_a(int p0) {}
    /** disableAutoRead */ public void func_150721_g() {}
    /** handleDisconnection */ public void func_179293_l() {}
}
