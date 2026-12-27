// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.network;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class NetHandlerPlayClient implements legacybridge.v1122.net.minecraft.network.play.INetHandlerPlayClient {
    /** sendPacket: a mod's channel packet (EnderStorage's tanks). shortcut: vanilla packets are dropped (Tinkers' digging packet: the server breaks the extra blocks itself) */
    public void func_147297_a(legacybridge.v1122.net.minecraft.network.Packet p0) {
        if (p0 instanceof legacybridge.v1122.net.minecraftforge.fml.common.network.internal.FMLProxyPacket p) legacybridge.facade.backend.Backend.Holder.get().sendToServer(p.channel(), p.legacyBridgeBytes());
        else legacybridge.facade.Stub.hit("NetHandlerPlayClient.func_147297_a(Lnet/minecraft/network/Packet;)V");
    }
    public static final NetHandlerPlayClient LEGACY_BRIDGE = new NetHandlerPlayClient();
    protected NetHandlerPlayClient() {}
    // ---- added by tools/stubgen --merge
    public com.mojang.authlib.GameProfile func_175105_e() {
        legacybridge.facade.Stub.hit("NetHandlerPlayClient.func_175105_e()Lcom/mojang/authlib/GameProfile;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.client.multiplayer.ClientAdvancementManager func_191982_f() {
        legacybridge.facade.Stub.hit("NetHandlerPlayClient.func_191982_f()Lnet/minecraft/client/multiplayer/ClientAdvancementManager;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.network.NetworkManager func_147298_b() {
        legacybridge.facade.Stub.hit("NetHandlerPlayClient.func_147298_b()Lnet/minecraft/network/NetworkManager;");
        return null;
    }
}
