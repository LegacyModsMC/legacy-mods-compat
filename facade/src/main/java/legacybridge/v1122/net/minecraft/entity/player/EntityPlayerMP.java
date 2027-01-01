package legacybridge.v1122.net.minecraft.entity.player;

import legacybridge.facade.backend.Backend;
import legacybridge.v1122.net.minecraft.advancements.PlayerAdvancements;

public class EntityPlayerMP extends EntityPlayer implements legacybridge.v1122.net.minecraft.inventory.IContainerListener {
    public legacybridge.v1122.net.minecraft.network.NetHandlerPlayServer field_71135_a;
    public legacybridge.v1122.net.minecraft.server.management.PlayerInteractionManager field_71134_c;
    public int field_71139_cq;
    /** canAttackPlayer: not where PvP is off */
    public boolean func_96122_a(EntityPlayer p0) { return func_184102_h() == null || func_184102_h().func_71219_W(); }
    /** getNextWindowId */
    public void func_71117_bO() { field_71139_cq = field_71139_cq % 100 + 1; }
    public void func_71053_j() {
        legacybridge.facade.Stub.hit("EntityPlayerMP.func_71053_j()V");
    }
    public void func_71128_l() {
        legacybridge.facade.Stub.hit("EntityPlayerMP.func_71128_l()V");
    }
    /** setPositionAndUpdate: through the connection, as 1.12.2 */
    public void func_70634_a(double p0, double p1, double p2) {
        if (field_71135_a != null) field_71135_a.func_147364_a(p0, p1, p2, field_70177_z, field_70125_A); else func_70107_b(p0, p1, p2);
    }
    // 1.12.2 private fields mods set by reflection around a dimension change (the Aether); kept so the lookup finds them, otherwise unused
    private boolean field_184851_cj; // invulnerableDimensionChange
    private int field_71144_ck = -99999999; // lastExperience
    private float field_71149_ch = -1.0E8F; // lastHealth
    private int field_71146_ci = -99999999; // lastFoodLevel
    /** getServerWorld. shortcut: null when the player's legacy world isn't a WorldServer (the bridge's player worlds are BridgedWorld); give players WorldServers if a mod relies on it. */
    public legacybridge.v1122.net.minecraft.world.WorldServer func_71121_q() { return field_70170_p instanceof legacybridge.v1122.net.minecraft.world.WorldServer ws ? ws : null; }
    public void func_145747_a(legacybridge.v1122.net.minecraft.util.text.ITextComponent p0) {
        Backend.Holder.get().chat(func_110124_au(), p0.func_150260_c(), false);
    }
    protected EntityPlayerMP() {}
    public PlayerAdvancements func_192039_O() {
        if (legacyBridgeAdvancements == null) legacyBridgeAdvancements = PlayerAdvancements.legacyBridgeNew();
        return legacyBridgeAdvancements;
    }
    private PlayerAdvancements legacyBridgeAdvancements;
    public legacybridge.v1122.net.minecraft.server.MinecraftServer field_71133_b = legacybridge.facade.world.BridgedWorld.server(); // mcServer: the one server stand-in
    public legacybridge.v1122.net.minecraft.stats.StatisticsManagerServer func_147099_x() {
        return legacybridge.v1122.net.minecraft.stats.StatisticsManagerServer.legacyBridgeOf(func_110124_au());
    }
    /** sendContainerToPlayer */
    public void func_71120_a(legacybridge.v1122.net.minecraft.inventory.Container p0) { Backend.Holder.get().resendInventory(this); }
    /** sendAllContents */
    public void func_71110_a(legacybridge.v1122.net.minecraft.inventory.Container p0, legacybridge.v1122.net.minecraft.util.NonNullList p1) { Backend.Holder.get().resendInventory(this); }
    public boolean field_71137_h; // isChangingQuantityOnly
}
