package legacybridge.v1122.net.minecraft.client.entity;

public abstract class AbstractClientPlayer extends legacybridge.v1122.net.minecraft.entity.player.EntityPlayer {
    protected AbstractClientPlayer() {}
    /** hasPlayerInfo: the skin is known, so cape layers draw */
    public boolean func_152122_n() { return true; }
    /** getSkinType: "default" or "slim", as the bridge last drew this player. */
    public String func_175154_l() { return legacyBridgeSkinType; }
    public String legacyBridgeSkinType = "default";
    /** As BridgedPlayer: an inventory and a container mods tell to sync (shortcut: no slots; the modern inventory syncs itself), and capabilities. */
    static void legacyBridgeInit(AbstractClientPlayer p) {
        p.field_71071_by = new legacybridge.v1122.net.minecraft.entity.player.InventoryPlayer(p);
        p.field_71069_bz = new legacybridge.v1122.net.minecraft.inventory.Container() {
            @Override public boolean func_75145_c(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer q) { return true; }
        };
        p.field_71070_bA = p.field_71069_bz;
        if (p.field_71075_bZ == null) p.field_71075_bZ = new legacybridge.v1122.net.minecraft.entity.player.PlayerCapabilities();
    }
    private double legacyBridgeLastX, legacyBridgeLastY = Double.NaN, legacyBridgeLastZ;
    /**
     * Once a client tick, what 1.12.2's onUpdate kept for drawing: last tick's position, the point the cape chases (updateCape) and the walk
     * bob. Capes swing by these.
     */
    public void legacyBridgeTrack(double x, double y, double z, boolean onGround) {
        if (Double.isNaN(legacyBridgeLastY)) { legacyBridgeLastX = x; legacyBridgeLastY = y; legacyBridgeLastZ = z; field_71094_bP = x; field_71095_bQ = y; field_71085_bR = z; }
        field_70169_q = legacyBridgeLastX; field_70167_r = legacyBridgeLastY; field_70166_s = legacyBridgeLastZ;
        func_70107_b(x, y, z); // with the box: mods search around players
        field_71091_bM = field_71094_bP; field_71096_bN = field_71095_bQ; field_71097_bO = field_71085_bR;
        double dx = x - field_71094_bP, dy = y - field_71095_bQ, dz = z - field_71085_bR;
        if (Math.abs(dx) > 10) field_71091_bM = field_71094_bP = x; else field_71094_bP += dx * 0.25;
        if (Math.abs(dy) > 10) field_71096_bN = field_71095_bQ = y; else field_71095_bQ += dy * 0.25;
        if (Math.abs(dz) > 10) field_71097_bO = field_71085_bR = z; else field_71085_bR += dz * 0.25;
        double mx = x - legacyBridgeLastX, mz = z - legacyBridgeLastZ;
        float walked = (float) Math.sqrt(mx * mx + mz * mz);
        field_71107_bF = field_71109_bG;
        field_71109_bG += ((onGround ? Math.min(0.1F, walked) : 0F) - field_71109_bG) * 0.4F;
        field_70141_P = field_70140_Q;
        field_70140_Q += walked * 0.6F;
        legacyBridgeLastX = x; legacyBridgeLastY = y; legacyBridgeLastZ = z;
    }
}
