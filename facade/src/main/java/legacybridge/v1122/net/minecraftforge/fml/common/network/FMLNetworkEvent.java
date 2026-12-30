// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.common.network;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FMLNetworkEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    legacybridge.v1122.net.minecraft.network.INetHandler legacyBridgeHandler;
    public legacybridge.v1122.net.minecraft.network.INetHandler getHandler() { return legacyBridgeHandler; }
    legacybridge.v1122.net.minecraft.network.NetworkManager legacyBridgeManager;
    public legacybridge.v1122.net.minecraft.network.NetworkManager getManager() { return legacyBridgeManager; }
    protected FMLNetworkEvent() {}

    public static class ClientConnectedToServerEvent extends legacybridge.v1122.net.minecraftforge.fml.common.network.FMLNetworkEvent {
        public ClientConnectedToServerEvent() { legacyBridgeManager = legacybridge.v1122.net.minecraft.network.NetworkManager.legacyBridgeClient(); }
    }

    public static class ClientCustomPacketEvent extends legacybridge.v1122.net.minecraftforge.fml.common.network.FMLNetworkEvent.CustomPacketEvent {
        protected ClientCustomPacketEvent() {}
        /** shortcut: no client net handler (null); give one when a mod's client handler uses it. */
        public ClientCustomPacketEvent(legacybridge.v1122.net.minecraftforge.fml.common.network.internal.FMLProxyPacket packet) { super(packet, null); }
    }

    public static class ClientDisconnectionFromServerEvent extends legacybridge.v1122.net.minecraftforge.fml.common.network.FMLNetworkEvent {
        public ClientDisconnectionFromServerEvent() {}
    }

    public static abstract class CustomPacketEvent extends legacybridge.v1122.net.minecraftforge.fml.common.network.FMLNetworkEvent {
        private legacybridge.v1122.net.minecraftforge.fml.common.network.internal.FMLProxyPacket packet;
        public legacybridge.v1122.net.minecraftforge.fml.common.network.internal.FMLProxyPacket getPacket() { return packet; }
        protected CustomPacketEvent() {}
        CustomPacketEvent(legacybridge.v1122.net.minecraftforge.fml.common.network.internal.FMLProxyPacket packet, legacybridge.v1122.net.minecraft.network.INetHandler handler) {
            this.packet = packet;
            this.legacyBridgeHandler = handler;
        }
    }

    public static class ServerCustomPacketEvent extends legacybridge.v1122.net.minecraftforge.fml.common.network.FMLNetworkEvent.CustomPacketEvent {
        protected ServerCustomPacketEvent() {}
        public ServerCustomPacketEvent(legacybridge.v1122.net.minecraftforge.fml.common.network.internal.FMLProxyPacket packet, legacybridge.v1122.net.minecraft.network.NetHandlerPlayServer handler) { super(packet, handler); }
    }
    // ---- added by tools/stubgen --merge
    public static class ServerConnectionFromClientEvent extends legacybridge.v1122.net.minecraftforge.fml.common.network.FMLNetworkEvent {
        public ServerConnectionFromClientEvent() {}
        public ServerConnectionFromClientEvent(legacybridge.v1122.net.minecraft.network.INetHandler handler) { this.legacyBridgeHandler = handler; }
    }
}
