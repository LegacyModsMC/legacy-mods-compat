// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.network;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class NetHandlerPlayServer implements legacybridge.v1122.net.minecraft.network.play.INetHandlerPlayServer, legacybridge.v1122.net.minecraft.util.ITickable {
    public legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP field_147369_b;
    public void func_147359_a(legacybridge.v1122.net.minecraft.network.Packet p0) {
        // a mod's raw channel packet (CodeChickenLib's PacketCustom.sendToPlayer: EnderStorage's window and tank packets): carried to this player as a modern payload
        if (p0 instanceof legacybridge.v1122.net.minecraftforge.fml.common.network.internal.FMLProxyPacket fp && field_147369_b instanceof legacybridge.facade.world.BridgedPlayer bp) {
            legacybridge.facade.backend.Backend.Holder.get().sendToClients(fp.channel(), fp.legacyBridgeBytes(), bp.legacyBridgeId());
            return;
        }
        // a block change: the modern server sends block changes itself (GraviSuite's drill resends each block it broke)
        if (!(p0 instanceof legacybridge.v1122.net.minecraft.network.play.server.SPacketBlockChange) && !legacybridge.facade.backend.Backend.Holder.get().sendPacket(field_147369_b, p0)) legacybridge.facade.Stub.hit("NetHandlerPlayServer.func_147359_a(Lnet/minecraft/network/Packet;)V");
    }
    protected NetHandlerPlayServer() {}
    /** The server's handler for one player's connection, as packet handlers see it (D20). */
    public static NetHandlerPlayServer legacyBridgeFor(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP player) {
        NetHandlerPlayServer h = new NetHandlerPlayServer();
        h.field_147369_b = player;
        return h;
    }
    // ---- added by tools/stubgen --merge
    /** setPlayerLocation: the legacy player and the real one move there. */
    public void func_147364_a(double p0, double p1, double p2, float p3, float p4) {
        if (field_147369_b == null) return;
        field_147369_b.func_70012_b(p0, p1, p2, p3, p4);
        legacybridge.facade.backend.Backend.Holder.get().moveEntity(field_147369_b);
    }
    // ---- added by tools/stubgen --merge
    // floatingTickCount and vehicleFloatingTickCount. Jetpacks write 0 to dodge the flying kick: -1 here, so the player tick sees the write
    public int field_147365_f = -1;
    public int field_184346_E = -1;

    /** Whether a mod reset either count since the last call. */
    public boolean legacyBridgeTakeFlightReset() {
        if (field_147365_f == -1 && field_184346_E == -1) return false;
        field_147365_f = field_184346_E = -1;
        return true;
    }
    public NetHandlerPlayServer(legacybridge.v1122.net.minecraft.server.MinecraftServer p0, legacybridge.v1122.net.minecraft.network.NetworkManager p1, legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP p2) {
        legacybridge.facade.Stub.hit("NetHandlerPlayServer.<init>(Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/network/NetworkManager;Lnet/minecraft/entity/player/EntityPlayerMP;)V");
    }
    public void func_147358_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketInput p0) {
        legacybridge.facade.Stub.hit("NetHandlerPlayServer.func_147358_a(Lnet/minecraft/network/play/client/CPacketInput;)V");
    }
    public void func_147347_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketPlayer p0) {
        legacybridge.facade.Stub.hit("NetHandlerPlayServer.func_147347_a(Lnet/minecraft/network/play/client/CPacketPlayer;)V");
    }
    public void func_147340_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketUseEntity p0) {
        legacybridge.facade.Stub.hit("NetHandlerPlayServer.func_147340_a(Lnet/minecraft/network/play/client/CPacketUseEntity;)V");
    }
    public void func_147342_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketClientStatus p0) {
        legacybridge.facade.Stub.hit("NetHandlerPlayServer.func_147342_a(Lnet/minecraft/network/play/client/CPacketClientStatus;)V");
    }
    public void func_147356_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketCloseWindow p0) {
        legacybridge.facade.Stub.hit("NetHandlerPlayServer.func_147356_a(Lnet/minecraft/network/play/client/CPacketCloseWindow;)V");
    }
    public void func_147351_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketClickWindow p0) {
        legacybridge.facade.Stub.hit("NetHandlerPlayServer.func_147351_a(Lnet/minecraft/network/play/client/CPacketClickWindow;)V");
    }
    public void func_147338_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketEnchantItem p0) {
        legacybridge.facade.Stub.hit("NetHandlerPlayServer.func_147338_a(Lnet/minecraft/network/play/client/CPacketEnchantItem;)V");
    }
    public void func_147344_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketCreativeInventoryAction p0) {
        legacybridge.facade.Stub.hit("NetHandlerPlayServer.func_147344_a(Lnet/minecraft/network/play/client/CPacketCreativeInventoryAction;)V");
    }
    public void func_147339_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketConfirmTransaction p0) {
        legacybridge.facade.Stub.hit("NetHandlerPlayServer.func_147339_a(Lnet/minecraft/network/play/client/CPacketConfirmTransaction;)V");
    }
    public void func_147343_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketUpdateSign p0) {
        legacybridge.facade.Stub.hit("NetHandlerPlayServer.func_147343_a(Lnet/minecraft/network/play/client/CPacketUpdateSign;)V");
    }
    public void func_147353_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketKeepAlive p0) {
        legacybridge.facade.Stub.hit("NetHandlerPlayServer.func_147353_a(Lnet/minecraft/network/play/client/CPacketKeepAlive;)V");
    }
    public void func_147341_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketTabComplete p0) {
        legacybridge.facade.Stub.hit("NetHandlerPlayServer.func_147341_a(Lnet/minecraft/network/play/client/CPacketTabComplete;)V");
    }
    public void func_147352_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketClientSettings p0) {
        legacybridge.facade.Stub.hit("NetHandlerPlayServer.func_147352_a(Lnet/minecraft/network/play/client/CPacketClientSettings;)V");
    }
    public void func_147349_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketCustomPayload p0) {
        legacybridge.facade.Stub.hit("NetHandlerPlayServer.func_147349_a(Lnet/minecraft/network/play/client/CPacketCustomPayload;)V");
    }
    // ---- added by tools/stubgen --merge
    public int field_147368_e;
    public int field_184343_A;
}
