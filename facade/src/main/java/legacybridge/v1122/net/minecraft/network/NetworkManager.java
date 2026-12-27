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
    public io.netty.channel.Channel channel() {
        legacybridge.facade.Stub.hit("NetworkManager.channel()Lio/netty/channel/Channel;");
        return null;
    }
    protected NetworkManager() {}
    // ---- added by tools/stubgen --merge
    public NetworkManager(legacybridge.v1122.net.minecraft.network.EnumPacketDirection p0) {
        legacybridge.facade.Stub.hit("NetworkManager.<init>(Lnet/minecraft/network/EnumPacketDirection;)V");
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
}
