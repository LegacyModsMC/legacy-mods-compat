// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class MessageContext {
    public final legacybridge.v1122.net.minecraftforge.fml.relauncher.Side side;
    private final legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP sender;
    public MessageContext(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP sender, legacybridge.v1122.net.minecraftforge.fml.relauncher.Side side) { this.sender = sender; this.side = side; }
    protected MessageContext() { this(null, legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.CLIENT); }
    /** getServerHandler: the sending player's connection (handler.player is the player) */
    public legacybridge.v1122.net.minecraft.network.NetHandlerPlayServer getServerHandler() { return sender == null ? null : legacybridge.v1122.net.minecraft.network.NetHandlerPlayServer.legacyBridgeFor(sender); }
    /** getClientHandler. shortcut: a handle without state; mods mostly use Minecraft.getMinecraft() instead */
    public legacybridge.v1122.net.minecraft.client.network.NetHandlerPlayClient getClientHandler() { return legacybridge.v1122.net.minecraft.client.network.NetHandlerPlayClient.LEGACY_BRIDGE; }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.network.INetHandler netHandler;
}
