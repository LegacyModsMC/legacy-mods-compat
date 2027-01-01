// Started as a GENERATED STUB (tools/stubgen); 1.12.2's indexed codec: a message is its discriminator byte + what encodeInto wrote.
package legacybridge.v1122.net.minecraftforge.fml.common.network;

import io.netty.channel.ChannelHandlerContext;
import java.util.List;
import legacybridge.v1122.net.minecraftforge.fml.common.network.internal.FMLProxyPacket;

@io.netty.channel.ChannelHandler.Sharable // as Forge: one codec instance goes into the client and the server pipeline of a channel
public abstract class FMLIndexedMessageToMessageCodec<A> extends io.netty.handler.codec.MessageToMessageCodec {
    private final java.util.Map<Byte, Class> types = new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.Map<Class, Byte> ids = new java.util.concurrent.ConcurrentHashMap<>();

    public FMLIndexedMessageToMessageCodec() {
        super(FMLProxyPacket.class, Object.class);
    }
    public FMLIndexedMessageToMessageCodec addDiscriminator(int p0, Class p1) {
        types.put((byte) p0, p1);
        ids.put(p1, (byte) p0);
        return this;
    }
    @Override public boolean acceptOutboundMessage(Object msg) { return ids.containsKey(msg.getClass()); }

    public abstract void encodeInto(ChannelHandlerContext p0, Object p1, io.netty.buffer.ByteBuf p2) throws Exception;
    public abstract void decodeInto(ChannelHandlerContext p0, io.netty.buffer.ByteBuf p1, Object p2);

    protected void encode(ChannelHandlerContext p0, Object p1, List p2) throws Exception {
        var buf = new legacybridge.v1122.net.minecraft.network.PacketBuffer(io.netty.buffer.Unpooled.buffer());
        buf.writeByte(ids.get(p1.getClass()));
        encodeInto(p0, p1, buf);
        String name = p0.channel() instanceof FMLEmbeddedChannel e ? e.legacyBridgeName() : "legacybridge";
        p2.add(new FMLProxyPacket(buf, name));
    }
    protected void decode(ChannelHandlerContext p0, FMLProxyPacket p1, List p2) throws Exception {
        var payload = p1.payload().duplicate();
        if (payload.readableBytes() < 1) return;
        byte id = payload.readByte();
        Class type = types.get(id);
        if (type == null) throw new IllegalStateException("undefined discriminator " + id + " on " + p1.channel());
        var c = type.getDeclaredConstructor();
        c.setAccessible(true);
        Object msg = c.newInstance();
        decodeInto(p0, payload.slice(), msg);
        p2.add(msg);
    }
    protected void decode(ChannelHandlerContext p0, Object p1, List p2) throws Exception {
        decode(p0, (FMLProxyPacket) p1, p2);
    }
    protected void testMessageValidity(FMLProxyPacket p0) {}
    public void exceptionCaught(ChannelHandlerContext p0, Throwable p1) {
        org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").warn("legacy channel codec failed", p1);
    }
    public void handlerAdded(ChannelHandlerContext p0) throws Exception { super.handlerAdded(p0); } // stub shadowed netty's
}
