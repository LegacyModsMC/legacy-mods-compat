package legacybridge.v1122.net.minecraftforge.fml.common.network;

import legacybridge.v1122.net.minecraft.network.INetHandler;
import legacybridge.v1122.net.minecraft.network.NetworkManager;
import legacybridge.v1122.net.minecraftforge.fml.common.network.internal.FMLProxyPacket;

public class FMLNetworkEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    INetHandler legacyBridgeHandler;
    public INetHandler getHandler() { return legacyBridgeHandler; }
    NetworkManager legacyBridgeManager;
    public NetworkManager getManager() { return legacyBridgeManager; }
    protected FMLNetworkEvent() {}

    public static class ClientConnectedToServerEvent extends FMLNetworkEvent {
        public ClientConnectedToServerEvent() { legacyBridgeManager = NetworkManager.legacyBridgeClient(); }
    }

    public static class ClientCustomPacketEvent extends FMLNetworkEvent.CustomPacketEvent {
        protected ClientCustomPacketEvent() {}
        /** shortcut: no client net handler (null); give one when a mod's client handler uses it. */
        public ClientCustomPacketEvent(FMLProxyPacket packet) { super(packet, null); }
    }

    public static class ClientDisconnectionFromServerEvent extends FMLNetworkEvent {
        public ClientDisconnectionFromServerEvent() {}
    }

    public static abstract class CustomPacketEvent extends FMLNetworkEvent {
        private FMLProxyPacket packet;
        public FMLProxyPacket getPacket() { return packet; }
        protected CustomPacketEvent() {}
        CustomPacketEvent(FMLProxyPacket packet, INetHandler handler) {
            this.packet = packet;
            this.legacyBridgeHandler = handler;
        }
    }

    public static class ServerCustomPacketEvent extends FMLNetworkEvent.CustomPacketEvent {
        protected ServerCustomPacketEvent() {}
        public ServerCustomPacketEvent(FMLProxyPacket packet, legacybridge.v1122.net.minecraft.network.NetHandlerPlayServer handler) { super(packet, handler); }
    }
    public static class ServerConnectionFromClientEvent extends FMLNetworkEvent {
        public ServerConnectionFromClientEvent() {}
        public ServerConnectionFromClientEvent(INetHandler handler) { this.legacyBridgeHandler = handler; }
    }
}
