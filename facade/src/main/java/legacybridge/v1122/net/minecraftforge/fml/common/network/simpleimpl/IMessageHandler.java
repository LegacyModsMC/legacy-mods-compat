// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IMessageHandler<REQ extends legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.IMessage, REPLY extends legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.IMessage> {
    /** onMessage: handle it; a non-null reply goes back to the sender */
    REPLY onMessage(REQ message, legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl.MessageContext ctx);
}
