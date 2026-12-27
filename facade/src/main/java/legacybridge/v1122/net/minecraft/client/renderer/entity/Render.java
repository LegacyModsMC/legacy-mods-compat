// Started as a GENERATED STUB (tools/stubgen); now 1.12.2's base entity renderer (D20 note "mod entities").
package legacybridge.v1122.net.minecraft.client.renderer.entity;

/** 1.12.2's entity renderer base: its manager, shadow size and texture binding; drawing goes through LegacyWorldRender. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class Render<T> {
    protected RenderManager field_76990_c; // renderManager
    public float field_76989_e;            // shadowSize
    protected float field_76987_f = 1F;    // shadowOpaque
    /** For the modern renderer's shadow. */
    public float legacyBridgeShadowOpaque() { return field_76987_f; }
    protected Render(RenderManager manager) { field_76990_c = manager; }
    /** doRender. shortcut: the base draws no name tag */
    public void func_76986_a(legacybridge.v1122.net.minecraft.entity.Entity p0, double p1, double p2, double p3, float p4, float p5) {}
    /** getEntityTexture (abstract in 1.12.2) */
    protected legacybridge.v1122.net.minecraft.util.ResourceLocation func_110775_a(legacybridge.v1122.net.minecraft.entity.Entity p0) { return null; }
    /** bindEntityTexture */
    protected boolean func_180548_c(legacybridge.v1122.net.minecraft.entity.Entity e) {
        var rl = func_110775_a(e);
        if (rl == null) return false;
        func_110776_a(rl);
        return true;
    }
    /** bindTexture */
    public void func_110776_a(legacybridge.v1122.net.minecraft.util.ResourceLocation rl) { legacybridge.facade.client.LegacyRender.bind(rl); }
    /** getRenderManager */
    public RenderManager func_177068_d() { return field_76990_c; }
    protected Render() {}
    // ---- added by tools/stubgen --merge
    public boolean field_188301_f;
    protected int func_188298_c(legacybridge.v1122.net.minecraft.entity.Entity p0) {
        legacybridge.facade.Stub.hit("Render.func_188298_c(Lnet/minecraft/entity/Entity;)I");
        return 0;
    }
    // ---- added by tools/stubgen --merge
    protected void func_177067_a(legacybridge.v1122.net.minecraft.entity.Entity p0, double p1, double p2, double p3) {
        legacybridge.facade.Stub.hit("Render.func_177067_a(Lnet/minecraft/entity/Entity;DDD)V");
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.client.gui.FontRenderer func_76983_a() {
        return legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71466_p; // getFontRendererFromRenderManager
    }
}
