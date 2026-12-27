// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.common.network;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FMLOutboundHandler extends io.netty.channel.ChannelOutboundHandlerAdapter {
    public static io.netty.util.AttributeKey FML_MESSAGETARGET = io.netty.util.AttributeKey.valueOf("fml:targetDelegate");
    public static io.netty.util.AttributeKey FML_MESSAGETARGETARGS = io.netty.util.AttributeKey.valueOf("fml:targetArgs");
    public void write(io.netty.channel.ChannelHandlerContext p0, java.lang.Object p1, io.netty.channel.ChannelPromise p2) {
        legacybridge.facade.Stub.hit("FMLOutboundHandler.write(Lio/netty/channel/ChannelHandlerContext;Ljava/lang/Object;Lio/netty/channel/ChannelPromise;)V");
    }
    protected FMLOutboundHandler() {}

    public enum OutboundTarget {
        NOWHERE, DISPATCHER, REPLY, PLAYER, ALL, DIMENSION, ALLAROUNDPOINT, TRACKING_POINT, TRACKING_ENTITY, TOSERVER;
    }
}
