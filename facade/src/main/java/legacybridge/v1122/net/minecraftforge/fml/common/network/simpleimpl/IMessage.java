package legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl;

public interface IMessage {
    default void fromBytes(io.netty.buffer.ByteBuf p0) {
        legacybridge.facade.Stub.hit("IMessage.fromBytes(Lio/netty/buffer/ByteBuf;)V");
    }
    default void toBytes(io.netty.buffer.ByteBuf p0) {
        legacybridge.facade.Stub.hit("IMessage.toBytes(Lio/netty/buffer/ByteBuf;)V");
    }
}
