package legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl;

public interface IMessageHandler<REQ extends IMessage, REPLY extends IMessage> {
    /** onMessage: handle it; a non-null reply goes back to the sender */
    REPLY onMessage(REQ message, MessageContext ctx);
}
