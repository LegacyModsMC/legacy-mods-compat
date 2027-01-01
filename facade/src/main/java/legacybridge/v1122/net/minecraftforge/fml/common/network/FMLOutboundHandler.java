package legacybridge.v1122.net.minecraftforge.fml.common.network;

import io.netty.util.AttributeKey;

public class FMLOutboundHandler extends io.netty.channel.ChannelOutboundHandlerAdapter {
    public static AttributeKey FML_MESSAGETARGET = AttributeKey.valueOf("fml:targetDelegate");
    public static AttributeKey FML_MESSAGETARGETARGS = AttributeKey.valueOf("fml:targetArgs");
    public void write(io.netty.channel.ChannelHandlerContext p0, Object p1, io.netty.channel.ChannelPromise p2) {
        legacybridge.facade.Stub.hit("FMLOutboundHandler.write(Lio/netty/channel/ChannelHandlerContext;Ljava/lang/Object;Lio/netty/channel/ChannelPromise;)V");
    }
    protected FMLOutboundHandler() {}

    public enum OutboundTarget {
        NOWHERE, DISPATCHER, REPLY, PLAYER, ALL, DIMENSION, ALLAROUNDPOINT, TRACKING_POINT, TRACKING_ENTITY, TOSERVER;
    }
}
