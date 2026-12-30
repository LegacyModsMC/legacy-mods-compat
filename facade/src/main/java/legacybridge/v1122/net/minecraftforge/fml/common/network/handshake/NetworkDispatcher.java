// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.common.network.handshake;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class NetworkDispatcher extends io.netty.channel.SimpleChannelInboundHandler<legacybridge.v1122.net.minecraft.network.Packet> implements io.netty.channel.ChannelOutboundHandler {
    public void serverToClientHandshake(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP p0) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.serverToClientHandshake(Lnet/minecraft/entity/player/EntityPlayerMP;)V");
    }
    protected void setModList(java.util.Map p0) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.setModList(Ljava/util/Map;)V");
    }
    public void insertIntoChannel() {
        legacybridge.facade.Stub.hit("NetworkDispatcher.insertIntoChannel()V");
    }
    public void clientToServerHandshake() {
        legacybridge.facade.Stub.hit("NetworkDispatcher.clientToServerHandshake()V");
    }
    public int serverInitiateHandshake() {
        legacybridge.facade.Stub.hit("NetworkDispatcher.serverInitiateHandshake()I");
        return 0;
    }
    public void clientListenForServerHandshake() {
        legacybridge.facade.Stub.hit("NetworkDispatcher.clientListenForServerHandshake()V");
    }
    public void completeClientSideConnection(legacybridge.v1122.net.minecraftforge.fml.common.network.handshake.NetworkDispatcher.ConnectionType p0) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.completeClientSideConnection(Lnet/minecraftforge/fml/common/network/handshake/NetworkDispatcher$ConnectionType;)V");
    }
    public void completeServerSideConnection(legacybridge.v1122.net.minecraftforge.fml.common.network.handshake.NetworkDispatcher.ConnectionType p0) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.completeServerSideConnection(Lnet/minecraftforge/fml/common/network/handshake/NetworkDispatcher$ConnectionType;)V");
    }
    protected void channelRead0(io.netty.channel.ChannelHandlerContext p0, legacybridge.v1122.net.minecraft.network.Packet p1) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/Packet;)V");
    }
    public boolean handleVanilla(legacybridge.v1122.net.minecraft.network.Packet p0) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.handleVanilla(Lnet/minecraft/network/Packet;)Z");
        return false;
    }
    public legacybridge.v1122.net.minecraft.network.INetHandler getNetHandler() {
        return player == null ? null : legacybridge.v1122.net.minecraft.network.NetHandlerPlayServer.legacyBridgeFor(player);
    }
    public java.util.Map getModList() {
        legacybridge.facade.Stub.hit("NetworkDispatcher.getModList()Ljava/util/Map;");
        return null;
    }
    public void userEventTriggered(io.netty.channel.ChannelHandlerContext p0, java.lang.Object p1) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.userEventTriggered(Lio/netty/channel/ChannelHandlerContext;Ljava/lang/Object;)V");
    }
    public void kickVanilla() {
        legacybridge.facade.Stub.hit("NetworkDispatcher.kickVanilla()V");
    }
    public void kickWithMessage(java.lang.String p0) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.kickWithMessage(Ljava/lang/String;)V");
    }
    public boolean handleClientSideCustomPacket(legacybridge.v1122.net.minecraft.network.play.server.SPacketCustomPayload p0, io.netty.channel.ChannelHandlerContext p1) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.handleClientSideCustomPacket(Lnet/minecraft/network/play/server/SPacketCustomPayload;Lio/netty/channel/ChannelHandlerContext;)Z");
        return false;
    }
    public boolean handleMultiPartCustomPacket(legacybridge.v1122.net.minecraft.network.play.server.SPacketCustomPayload p0, io.netty.channel.ChannelHandlerContext p1) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.handleMultiPartCustomPacket(Lnet/minecraft/network/play/server/SPacketCustomPayload;Lio/netty/channel/ChannelHandlerContext;)Z");
        return false;
    }
    public boolean handleServerSideCustomPacket(legacybridge.v1122.net.minecraft.network.play.client.CPacketCustomPayload p0, io.netty.channel.ChannelHandlerContext p1) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.handleServerSideCustomPacket(Lnet/minecraft/network/play/client/CPacketCustomPayload;Lio/netty/channel/ChannelHandlerContext;)Z");
        return false;
    }
    /** to the player this connection is for */
    public void sendProxy(legacybridge.v1122.net.minecraftforge.fml.common.network.internal.FMLProxyPacket p0) { if (player instanceof legacybridge.facade.world.BridgedPlayer bp) legacybridge.facade.backend.Backend.Holder.get().sendToClients(p0.channel(), p0.legacyBridgeBytes(), bp.legacyBridgeId()); }
    public void rejectHandshake(java.lang.String p0) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.rejectHandshake(Ljava/lang/String;)V");
    }
    public void bind(io.netty.channel.ChannelHandlerContext p0, java.net.SocketAddress p1, io.netty.channel.ChannelPromise p2) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.bind(Lio/netty/channel/ChannelHandlerContext;Ljava/net/SocketAddress;Lio/netty/channel/ChannelPromise;)V");
    }
    public void connect(io.netty.channel.ChannelHandlerContext p0, java.net.SocketAddress p1, java.net.SocketAddress p2, io.netty.channel.ChannelPromise p3) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.connect(Lio/netty/channel/ChannelHandlerContext;Ljava/net/SocketAddress;Ljava/net/SocketAddress;Lio/netty/channel/ChannelPromise;)V");
    }
    public void disconnect(io.netty.channel.ChannelHandlerContext p0, io.netty.channel.ChannelPromise p1) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.disconnect(Lio/netty/channel/ChannelHandlerContext;Lio/netty/channel/ChannelPromise;)V");
    }
    public void close(io.netty.channel.ChannelHandlerContext p0, io.netty.channel.ChannelPromise p1) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.close(Lio/netty/channel/ChannelHandlerContext;Lio/netty/channel/ChannelPromise;)V");
    }
    public void deregister(io.netty.channel.ChannelHandlerContext p0, io.netty.channel.ChannelPromise p1) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.deregister(Lio/netty/channel/ChannelHandlerContext;Lio/netty/channel/ChannelPromise;)V");
    }
    public void read(io.netty.channel.ChannelHandlerContext p0) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.read(Lio/netty/channel/ChannelHandlerContext;)V");
    }
    public void write(io.netty.channel.ChannelHandlerContext p0, java.lang.Object p1, io.netty.channel.ChannelPromise p2) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.write(Lio/netty/channel/ChannelHandlerContext;Ljava/lang/Object;Lio/netty/channel/ChannelPromise;)V");
    }
    public void flush(io.netty.channel.ChannelHandlerContext p0) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.flush(Lio/netty/channel/ChannelHandlerContext;)V");
    }
    public void completeHandshake(legacybridge.v1122.net.minecraftforge.fml.relauncher.Side p0) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.completeHandshake(Lnet/minecraftforge/fml/relauncher/Side;)V");
    }
    public void completeClientHandshake() {
        legacybridge.facade.Stub.hit("NetworkDispatcher.completeClientHandshake()V");
    }
    public void abortClientHandshake(java.lang.String p0) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.abortClientHandshake(Ljava/lang/String;)V");
    }
    public void exceptionCaught(io.netty.channel.ChannelHandlerContext p0, java.lang.Throwable p1) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.exceptionCaught(Lio/netty/channel/ChannelHandlerContext;Ljava/lang/Throwable;)V");
    }
    public void cleanAttributes(io.netty.channel.ChannelHandlerContext p0) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.cleanAttributes(Lio/netty/channel/ChannelHandlerContext;)V");
    }
    public void setOverrideDimension(int p0) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.setOverrideDimension(I)V");
    }
    public int getOverrideDimension(legacybridge.v1122.net.minecraft.network.play.server.SPacketJoinGame p0) {
        legacybridge.facade.Stub.hit("NetworkDispatcher.getOverrideDimension(Lnet/minecraft/network/play/server/SPacketJoinGame;)I");
        return 0;
    }
    public legacybridge.v1122.net.minecraftforge.fml.common.network.handshake.NetworkDispatcher.ConnectionType getConnectionType() {
        legacybridge.facade.Stub.hit("NetworkDispatcher.getConnectionType()Lnet/minecraftforge/fml/common/network/handshake/NetworkDispatcher$ConnectionType;");
        return null;
    }
    protected NetworkDispatcher() {}

    public enum ConnectionType {
        MODDED, BUKKIT, VANILLA;
    }
    // ---- added by tools/stubgen --merge
    public static io.netty.util.AttributeKey FML_DISPATCHER = io.netty.util.AttributeKey.valueOf("fml:dispatcher");
    private legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP player;
    public static NetworkDispatcher legacyBridgeFor(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP player) { var d = new NetworkDispatcher(); d.player = player; return d; }
}
