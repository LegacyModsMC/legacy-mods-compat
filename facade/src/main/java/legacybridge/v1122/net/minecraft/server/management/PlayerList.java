// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.server.management;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class PlayerList {
    public static final PlayerList LEGACY_BRIDGE = new PlayerList() {};
    /** canSendCommands: is that player an operator */
    public boolean func_152596_g(com.mojang.authlib.GameProfile profile) {
        if (profile == null || profile.id() == null) return false;
        for (var w : legacybridge.facade.world.BridgedWorld.serverWorlds()) if (w.access() != null) return w.access().isOperator(profile.id());
        return false;
    }
    /** getPlayers: the legacy players in the server's worlds */
    public java.util.List func_181057_v() {
        java.util.List out = new java.util.ArrayList();
        for (var w : legacybridge.facade.world.BridgedWorld.serverWorlds()) if (w.field_73010_i != null) out.addAll(w.field_73010_i);
        return out;
    }
    protected PlayerList() {}
    // ---- added by tools/stubgen --merge
    /** sendMessage to every player */
    public void func_148539_a(legacybridge.v1122.net.minecraft.util.text.ITextComponent text) {
        for (Object p : func_181057_v()) if (p instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer ep) ep.func_145747_a(text);
    }
    /** getPlayerByUUID: the legacy stand-in of a player in any level (null if none) */
    public legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP func_177451_a(java.util.UUID id) {
        for (Object p : func_181057_v()) if (p instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP mp && id.equals(mp.func_110124_au())) return mp;
        return null;
    }
    // ---- added by tools/stubgen --merge
    public void func_72375_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP p0, legacybridge.v1122.net.minecraft.world.WorldServer p1) {
        legacybridge.facade.Stub.hit("PlayerList.func_72375_a(Lnet/minecraft/entity/player/EntityPlayerMP;Lnet/minecraft/world/WorldServer;)V");
    }
    /** getEntityViewDistance: how far players see, in blocks (IC2 Classic sends effects that far) */
    public int func_72372_a() { return legacybridge.facade.backend.Backend.Holder.get().viewDistance() * 16 - 16; }
    public legacybridge.v1122.net.minecraft.server.management.UserListOps func_152603_m() {
        legacybridge.facade.Stub.hit("PlayerList.func_152603_m()Lnet/minecraft/server/management/UserListOps;");
        return null;
    }
    public void func_72354_b(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP p0, legacybridge.v1122.net.minecraft.world.WorldServer p1) {
        legacybridge.facade.Stub.hit("PlayerList.func_72354_b(Lnet/minecraft/entity/player/EntityPlayerMP;Lnet/minecraft/world/WorldServer;)V");
    }
    public void func_72385_f(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP p0) {
        legacybridge.facade.Stub.hit("PlayerList.func_72385_f(Lnet/minecraft/entity/player/EntityPlayerMP;)V");
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.stats.StatisticsManagerServer func_152602_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0) {
        return p0 == null ? null : legacybridge.v1122.net.minecraft.stats.StatisticsManagerServer.legacyBridgeOf(p0.func_110124_au());
    }
    /** sendPacketToAllPlayers */
    public void func_148540_a(legacybridge.v1122.net.minecraft.network.Packet p0) { for (Object p : func_181057_v()) ((legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP) p).field_71135_a.func_147359_a(p0); }
    /** sendPacketToAllPlayersInDimension */
    public void func_148537_a(legacybridge.v1122.net.minecraft.network.Packet p0, int p1) { for (Object p : func_181057_v()) if (p instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP mp && mp.field_71093_bK == p1) mp.field_71135_a.func_147359_a(p0); }
    /** getPlayerByUsername */
    public legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP func_152612_a(java.lang.String p0) {
        for (Object p : func_181057_v()) if (p instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP mp && mp.func_70005_c_().equalsIgnoreCase(p0)) return mp;
        return null;
    }
    /** sendToAllNearExcept */
    public void func_148543_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, double p1, double p2, double p3, double p4, int p5, legacybridge.v1122.net.minecraft.network.Packet p6) {
        for (Object p : func_181057_v())
            if (p instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP mp && mp != p0 && mp.field_71093_bK == p5 && mp.func_70092_e(p1, p2, p3) < p4 * p4) mp.field_71135_a.func_147359_a(p6);
    }
    // ---- added by tools/stubgen --merge
    // D22: dimension changes go through the bridge (the modern entity moves; the teleporter places the legacy one)
    public void transferPlayerToDimension(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP p0, int p1, legacybridge.v1122.net.minecraft.world.Teleporter p2) { legacybridge.facade.backend.Backend.Holder.get().changeDimension(p0, p1, p2); }
    public void transferPlayerToDimension(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP p0, int p1, legacybridge.v1122.net.minecraftforge.common.util.ITeleporter p2) { legacybridge.facade.backend.Backend.Holder.get().changeDimension(p0, p1, p2); }
    /** transferEntityToWorld. shortcut: same path as changeDimension (the old world's removeEntity before it is harmless: the modern entity is moved, not respawned). */
    public void transferEntityToWorld(legacybridge.v1122.net.minecraft.entity.Entity p0, int p1, legacybridge.v1122.net.minecraft.world.WorldServer p2, legacybridge.v1122.net.minecraft.world.WorldServer p3, legacybridge.v1122.net.minecraft.world.Teleporter p4) {
        if (p3 != null) legacybridge.facade.backend.Backend.Holder.get().changeDimension(p0, p3.field_73011_w.getDimension(), p4);
    }
    /** sendMessage(text, isSystem) */
    public void func_148544_a(legacybridge.v1122.net.minecraft.util.text.ITextComponent p0, boolean p1) { func_148539_a(p0); }
    // ---- added by tools/stubgen --merge
    public int func_72395_o() {
        return legacybridge.facade.backend.Backend.Holder.get().viewDistance(); // getViewDistance
    }
}
