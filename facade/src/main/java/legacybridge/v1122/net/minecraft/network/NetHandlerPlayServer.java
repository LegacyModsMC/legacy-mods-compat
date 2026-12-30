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
        h.field_147371_a = NetworkManager.legacyBridgeFor(player);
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
        field_147371_a = p1; field_147369_b = p2;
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
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.network.NetworkManager field_147371_a;
    // ---- added by tools/stubgen --merge
    public void func_194028_b(legacybridge.v1122.net.minecraft.util.text.ITextComponent p0) {
        legacybridge.facade.Stub.hit("NetHandlerPlayServer.func_194028_b(Lnet/minecraft/util/text/ITextComponent;)V");
    }
    // the packets the modern server handles itself, for a mod's fake player to override
    /** processVehicleMove */ public void func_184338_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketVehicleMove p0) {}
    /** processConfirmTeleport */ public void func_184339_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketConfirmTeleport p0) {}
    /** processPlayerDigging */ public void func_147345_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketPlayerDigging p0) {}
    /** processTryUseItemOnBlock */ public void func_184337_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketPlayerTryUseItemOnBlock p0) {}
    /** processTryUseItem */ public void func_147346_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketPlayerTryUseItem p0) {}
    /** handleSpectate */ public void func_175088_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketSpectate p0) {}
    /** handleResourcePackStatus */ public void func_175086_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketResourcePackStatus p0) {}
    /** processSteerBoat */ public void func_184340_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketSteerBoat p0) {}
    /** processHeldItemChange */ public void func_147355_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketHeldItemChange p0) {}
    /** processChatMessage */ public void func_147354_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketChatMessage p0) {}
    /** handleAnimation */ public void func_175087_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketAnimation p0) {}
    /** processEntityAction */ public void func_147357_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketEntityAction p0) {}
    /** processPlayerAbilities */ public void func_147348_a(legacybridge.v1122.net.minecraft.network.play.client.CPacketPlayerAbilities p0) {}
    /** onDisconnect */ public void func_147231_a(legacybridge.v1122.net.minecraft.util.text.ITextComponent p0) {}
    /** setPlayerLocation. shortcut: the set of relative axes is ignored */ public void func_175089_a(double p0, double p1, double p2, float p3, float p4, java.util.Set p5) { func_147364_a(p0, p1, p2, p3, p4); }
}
