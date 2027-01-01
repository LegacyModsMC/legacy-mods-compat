package legacybridge.v1122.net.minecraftforge.fml.common.network.simpleimpl;

import legacybridge.v1122.net.minecraftforge.fml.relauncher.Side;

public class MessageContext {
    public final Side side;
    private final legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP sender;
    public MessageContext(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP sender, Side side) { this.sender = sender; this.side = side; }
    protected MessageContext() { this(null, Side.CLIENT); }
    /** getServerHandler: the sending player's connection (handler.player is the player) */
    public legacybridge.v1122.net.minecraft.network.NetHandlerPlayServer getServerHandler() { return sender == null ? null : legacybridge.v1122.net.minecraft.network.NetHandlerPlayServer.legacyBridgeFor(sender); }
    /** getClientHandler. shortcut: a handle without state; mods mostly use Minecraft.getMinecraft() instead */
    public legacybridge.v1122.net.minecraft.client.network.NetHandlerPlayClient getClientHandler() { return legacybridge.v1122.net.minecraft.client.network.NetHandlerPlayClient.LEGACY_BRIDGE; }
    public legacybridge.v1122.net.minecraft.network.INetHandler netHandler;
}
