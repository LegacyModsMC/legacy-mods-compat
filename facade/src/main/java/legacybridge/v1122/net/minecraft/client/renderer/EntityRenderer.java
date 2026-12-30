// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityRenderer implements legacybridge.v1122.net.minecraft.client.resources.IResourceManagerReloadListener {
    public static boolean field_78517_a;
    public void func_175072_h() {
        legacybridge.facade.client.LegacyWorldRender.lightmapOn(false); // disableLightmap
    }
    public void func_180436_i() {
        legacybridge.facade.client.LegacyWorldRender.lightmapOn(true); // enableLightmap
    }
    protected EntityRenderer() {}
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.client.Minecraft field_78531_r;
    public float field_78530_s;
    public legacybridge.v1122.net.minecraft.client.renderer.ItemRenderer field_78516_c;
    public float field_78491_C;
    public boolean field_78500_U;
    public int field_175079_V;
    public boolean field_175078_W;
    public double field_78503_V;
    public double field_78502_W;
    public double field_78509_X;
    public float func_78481_a(float p0, boolean p1) {
        legacybridge.facade.Stub.hit("EntityRenderer.func_78481_a(FZ)F");
        return 0F;
    }
    public void func_78482_e(float p0) {
        legacybridge.facade.Stub.hit("EntityRenderer.func_78482_e(F)V");
    }
    public void func_78475_f(float p0) {
        legacybridge.facade.Stub.hit("EntityRenderer.func_78475_f(F)V");
    }
    public void func_180437_a(legacybridge.v1122.net.minecraft.client.renderer.RenderGlobal p0, float p1, int p2, double p3, double p4, double p5) {
        legacybridge.facade.Stub.hit("EntityRenderer.func_180437_a(Lnet/minecraft/client/renderer/RenderGlobal;FIDDD)V");
    }
    public void func_78474_d(float p0) {
        legacybridge.facade.Stub.hit("EntityRenderer.func_78474_d(F)V");
    }
    public void func_78468_a(int p0, float p1) {
        legacybridge.facade.Stub.hit("EntityRenderer.func_78468_a(IF)V");
    }
    /** fogColorRed, fogColorGreen, fogColorBlue */
    public float field_175080_Q, field_175082_R, field_175081_S;
    /** updateFogColor */
    public void func_78466_h(float p0) {
        legacybridge.facade.Stub.hit("EntityRenderer.func_78466_h(F)V");
    }
    // ---- added by tools/stubgen --merge
    public void func_191514_d(boolean p0) {
        legacybridge.facade.Stub.hit("EntityRenderer.func_191514_d(Z)V");
    }
    public legacybridge.v1122.net.minecraft.client.gui.MapItemRenderer mapItemRenderer = new legacybridge.v1122.net.minecraft.client.gui.MapItemRenderer();
    /** getMapItemRenderer */
    public legacybridge.v1122.net.minecraft.client.gui.MapItemRenderer func_147701_i() { return mapItemRenderer; }
    public static int field_78515_b;
    /** setupCameraTransform. shortcut: the bridge sets the camera itself where mods draw in the world; Logistics Pipes' HUD glasses set it up from a frame tick and need this */
    public void func_78479_a(float p0, int p1) {
        legacybridge.facade.Stub.hit("EntityRenderer.func_78479_a(FI)V");
    }
    /** setupOverlayRendering: windows and overlays are drawn that way already */
    public void func_78478_c() {}
}
