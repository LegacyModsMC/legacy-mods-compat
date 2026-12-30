package legacybridge.v1122.net.minecraftforge.fml.common.network.internal;

/** Forge 1.12.2's raw channel packet (D20): a channel name and its bytes; the bridge carries it as a modern payload. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FMLProxyPacket implements legacybridge.v1122.net.minecraft.network.Packet {
    private final legacybridge.v1122.net.minecraft.network.PacketBuffer payload;
    private final String channel;
    private legacybridge.v1122.net.minecraftforge.fml.common.network.handshake.NetworkDispatcher dispatcher;
    private legacybridge.v1122.net.minecraft.network.INetHandler handler;
    public FMLProxyPacket legacyBridgeFrom(legacybridge.v1122.net.minecraft.network.INetHandler h) {
        handler = h;
        if (h instanceof legacybridge.v1122.net.minecraft.network.NetHandlerPlayServer s) dispatcher = (legacybridge.v1122.net.minecraftforge.fml.common.network.handshake.NetworkDispatcher) s.field_147371_a.channel().attr(legacybridge.v1122.net.minecraftforge.fml.common.network.handshake.NetworkDispatcher.FML_DISPATCHER).get();
        return this;
    }

    public FMLProxyPacket(legacybridge.v1122.net.minecraft.network.play.server.SPacketCustomPayload p0) {
        legacybridge.facade.Stub.hit("FMLProxyPacket.<init>(Lnet/minecraft/network/play/server/SPacketCustomPayload;)V");
        payload = null; channel = null;
    }
    public FMLProxyPacket(legacybridge.v1122.net.minecraft.network.PacketBuffer payload, String channel) {
        this.payload = payload;
        this.channel = channel;
    }
    public String channel() { return channel; }
    public io.netty.buffer.ByteBuf payload() { return payload; }

    /** The readable bytes, as sent (the buffer's reader index is left alone). */
    public byte[] legacyBridgeBytes() {
        byte[] out = new byte[payload.readableBytes()];
        payload.getBytes(payload.readerIndex(), out);
        return out;
    }
    // ---- added by tools/stubgen --merge
    /** whose connection it came in on */
    public legacybridge.v1122.net.minecraft.network.INetHandler handler() { return handler; }
    public void setDispatcher(legacybridge.v1122.net.minecraftforge.fml.common.network.handshake.NetworkDispatcher p0) { dispatcher = p0; }
    public legacybridge.v1122.net.minecraftforge.fml.common.network.handshake.NetworkDispatcher getDispatcher() { return dispatcher; }
}
