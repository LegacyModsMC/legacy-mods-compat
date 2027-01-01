package legacybridge.v1122.net.minecraft.client.renderer.tileentity;

import legacybridge.v1122.net.minecraft.tileentity.TileEntity;

public class TileEntityRendererDispatcher {
    /** Forge's buffer for fast tile entity renderers (mods read it by reflection). shortcut: fast TESR batching isn't drawn through it. */
    private final legacybridge.v1122.net.minecraft.client.renderer.Tessellator batchBuffer = new legacybridge.v1122.net.minecraft.client.renderer.Tessellator(0x200000);
    public static TileEntityRendererDispatcher field_147556_a = new TileEntityRendererDispatcher(); // instance
    /** renderers by tile entity class (ClientRegistry.bindTileEntitySpecialRenderer) */
    public final java.util.Map<Class, TileEntitySpecialRenderer> field_147559_m = new java.util.concurrent.ConcurrentHashMap<>();
    public legacybridge.v1122.net.minecraft.world.World field_147550_f; // world
    public static double field_147554_b, field_147555_c, field_147552_d; // staticPlayerX/Y/Z
    /** entityX/Y/Z (the camera) and renderEngine, read by TESRs through the dispatcher */
    public double field_147560_j, field_147561_k, field_147558_l;
    public legacybridge.v1122.net.minecraft.client.renderer.texture.TextureManager field_147553_e = legacybridge.v1122.net.minecraft.client.renderer.texture.TextureManager.LEGACY_BRIDGE;
    protected TileEntityRendererDispatcher() {}

    /** getRenderer: the one bound to the class or its nearest superclass, as 1.12.2 */
    public TileEntitySpecialRenderer func_147546_a(Class c) {
        var r = field_147559_m.get(c);
        if (r == null && c != TileEntity.class && c.getSuperclass() != null) {
            r = func_147546_a(c.getSuperclass());
            if (r != null) field_147559_m.put(c, r);
        }
        return r;
    }
    /** getRenderer (by tile entity) */
    public TileEntitySpecialRenderer func_147547_b(TileEntity te) { return te == null ? null : func_147546_a(te.getClass()); }
    /** render a tile entity at a place relative to the drawing origin */
    public void func_147549_a(TileEntity te, double x, double y, double z, float partialTicks) {
        func_192854_a(te, x, y, z, partialTicks, -1, 1F);
    }
    /** render, with the breaking stage (-1: none) and alpha */
    public void func_192854_a(TileEntity te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        var r = func_147547_b(te);
        if (r != null) r.func_192841_a(te, x, y, z, partialTicks, destroyStage, alpha);
    }
    /** Forge's batched fast TESRs: nothing to batch here */
    public void preDrawBatch() {}
    public void drawBatch(int pass) {}
    public legacybridge.v1122.net.minecraft.entity.Entity field_147551_g;
    public float field_147562_h;
    public float field_147563_i;
}
