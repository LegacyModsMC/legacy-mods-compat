// Started as a GENERATED STUB (tools/stubgen); channel identity + listener registration hand-implemented.
// Sending is still stubbed: packet transport arrives in Phase 4 (custom payloads in Tier 3).
package legacybridge.v1122.net.minecraftforge.fml.common.network;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FMLEventChannel {
    private final String name;
    private final java.util.List<Object> listeners = new java.util.concurrent.CopyOnWriteArrayList<>();

    FMLEventChannel(String name) { this.name = name; }

    /** Channel name as given by the mod (1.12.2 limit: 20 chars, enforced by NetworkRegistry). */
    public String channelName() { return name; }

    /** Objects whose @SubscribeEvent methods receive this channel's packet events. */
    public java.util.List<Object> listeners() { return java.util.Collections.unmodifiableList(listeners); }

    private final legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.EventBus bus = new legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.EventBus();

    public void register(java.lang.Object p0) {
        listeners.add(java.util.Objects.requireNonNull(p0, "listener"));
        bus.register(p0);
    }

    // sending (D20): the bridge carries the packet's bytes on a modern payload
    public void sendToAll(legacybridge.v1122.net.minecraftforge.fml.common.network.internal.FMLProxyPacket p) {
        legacybridge.facade.backend.Backend.Holder.get().sendToClients(name, p.legacyBridgeBytes(), null);
    }
    public void sendTo(legacybridge.v1122.net.minecraftforge.fml.common.network.internal.FMLProxyPacket p, legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP player) {
        if (player instanceof legacybridge.facade.world.BridgedPlayer bp) legacybridge.facade.backend.Backend.Holder.get().sendToClients(name, p.legacyBridgeBytes(), bp.legacyBridgeId());
    }
    public void sendToServer(legacybridge.v1122.net.minecraftforge.fml.common.network.internal.FMLProxyPacket p) {
        legacybridge.facade.backend.Backend.Holder.get().sendToServer(name, p.legacyBridgeBytes());
    }

    /** Set by a SimpleNetworkWrapper on its own channel: it decodes the bytes itself (no packet events). */
    public java.util.function.BiConsumer<byte[], legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP> legacyBridgeRaw;

    /** A packet arrived for this channel: from a player (server side), or from the server (sender null, client side). */
    public void legacyBridgeReceive(byte[] data, legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP sender) {
        if (legacyBridgeRaw != null) { legacyBridgeRaw.accept(data, sender); return; }
        var packet = new legacybridge.v1122.net.minecraftforge.fml.common.network.internal.FMLProxyPacket(
                new legacybridge.v1122.net.minecraft.network.PacketBuffer(io.netty.buffer.Unpooled.wrappedBuffer(data)), name);
        bus.post(sender == null ? new FMLNetworkEvent.ClientCustomPacketEvent(packet)
                : new FMLNetworkEvent.ServerCustomPacketEvent(packet, legacybridge.v1122.net.minecraft.network.NetHandlerPlayServer.legacyBridgeFor(sender)));
    }
}
