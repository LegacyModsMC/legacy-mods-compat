package legacybridge.v1122.net.minecraft.client.network;

public class NetHandlerPlayClient implements legacybridge.v1122.net.minecraft.network.play.INetHandlerPlayClient {
    /** sendPacket: a mod's channel packet (EnderStorage's tanks). shortcut: vanilla packets are dropped (Tinkers' digging packet: the server breaks the extra blocks itself) */
    public void func_147297_a(legacybridge.v1122.net.minecraft.network.Packet p0) {
        if (p0 instanceof legacybridge.v1122.net.minecraftforge.fml.common.network.internal.FMLProxyPacket p) legacybridge.facade.backend.Backend.Holder.get().sendToServer(p.channel(), p.legacyBridgeBytes());
        else legacybridge.facade.Stub.hit("NetHandlerPlayClient.func_147297_a(Lnet/minecraft/network/Packet;)V");
    }
    public static final NetHandlerPlayClient LEGACY_BRIDGE = new NetHandlerPlayClient();
    protected NetHandlerPlayClient() {}
}
