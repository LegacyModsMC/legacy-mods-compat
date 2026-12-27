// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.common.network;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FMLEmbeddedChannel extends io.netty.channel.embedded.EmbeddedChannel {
    public legacybridge.v1122.net.minecraft.network.Packet generatePacketFrom(java.lang.Object p0) {
        legacybridge.facade.Stub.hit("FMLEmbeddedChannel.generatePacketFrom(Ljava/lang/Object;)Lnet/minecraft/network/Packet;");
        return null;
    }
    /** The pipeline name of the first handler of that type, as FML (mods add their own handlers after the codec). */
    public java.lang.String findChannelHandlerNameForType(java.lang.Class type) {
        for (java.util.Map.Entry<String, io.netty.channel.ChannelHandler> e : pipeline()) if (type.isInstance(e.getValue())) return e.getKey();
        return null;
    }
    public void cleanAttributes() {
        legacybridge.facade.Stub.hit("FMLEmbeddedChannel.cleanAttributes()V");
    }
    /** The FML packets that reach the head of this side's pipeline go out on the bridge's channel transport (D20), to the target the mod set in FMLOutboundHandler's attributes. */
    FMLEmbeddedChannel(String name, io.netty.channel.ChannelHandler... handlers) {
        super(new io.netty.channel.ChannelOutboundHandlerAdapter() {
            @Override public void write(io.netty.channel.ChannelHandlerContext ctx, Object msg, io.netty.channel.ChannelPromise promise) {
                try {
                    if (msg instanceof legacybridge.v1122.net.minecraftforge.fml.common.network.internal.FMLProxyPacket p) dispatch(ctx.channel(), name, p.legacyBridgeBytes());
                } finally {
                    io.netty.util.ReferenceCountUtil.release(msg);
                    promise.setSuccess();
                }
            }
        });
        this.name = name;
        pipeline().addLast(handlers);
    }
    protected FMLEmbeddedChannel() { this("legacybridge"); }

    private final String name;
    public String legacyBridgeName() { return name; }

    private static void dispatch(io.netty.channel.Channel ch, String name, byte[] bytes) {
        var b = legacybridge.facade.backend.Backend.Holder.get();
        Object target = ch.attr(FMLOutboundHandler.FML_MESSAGETARGET).get();
        Object args = ch.attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).get();
        if (target == FMLOutboundHandler.OutboundTarget.TOSERVER) b.sendToServer(name, bytes);
        else if (target == FMLOutboundHandler.OutboundTarget.ALL) b.sendToClients(name, bytes, null);
        else if (target == FMLOutboundHandler.OutboundTarget.PLAYER) { if (args instanceof legacybridge.facade.world.BridgedPlayer bp) b.sendToClients(name, bytes, bp.legacyBridgeId()); }
        else if (target == FMLOutboundHandler.OutboundTarget.DIMENSION) b.sendToClientsNear(name, bytes, (Integer) args, 0, 0, 0, -1);
        else if ((target == FMLOutboundHandler.OutboundTarget.ALLAROUNDPOINT || target == FMLOutboundHandler.OutboundTarget.TRACKING_POINT) && args instanceof NetworkRegistry.TargetPoint t)
            b.sendToClientsNear(name, bytes, t.dimension, t.x, t.y, t.z, t.range);
        // shortcut: REPLY, DISPATCHER and TRACKING_ENTITY are dropped (no mod in the sets uses them), add them when one does
        else org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").debug("{}: packet to unsupported target {} dropped", name, target);
    }

    /** A packet from the other side: through this side's handlers (a player's packet on the server, sender null on the client). */
    public void legacyBridgeReceive(byte[] data, legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP sender) {
        attr(NetworkRegistry.NET_HANDLER).set(sender == null ? legacybridge.v1122.net.minecraft.client.network.NetHandlerPlayClient.LEGACY_BRIDGE : legacybridge.v1122.net.minecraft.network.NetHandlerPlayServer.legacyBridgeFor(sender));
        writeInbound(new legacybridge.v1122.net.minecraftforge.fml.common.network.internal.FMLProxyPacket(
                new legacybridge.v1122.net.minecraft.network.PacketBuffer(io.netty.buffer.Unpooled.wrappedBuffer(data)), name));
        releaseInbound();
    }
}
