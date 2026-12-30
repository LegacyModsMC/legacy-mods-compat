// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GlStateManager {
    /** pushAttrib */
    public static void func_179123_a() { legacybridge.facade.client.LegacyRender.pushAttrib(); }
    /** popAttrib */
    public static void func_179099_b() { legacybridge.facade.client.LegacyRender.popAttrib(); }
    public static void func_179118_c() {
        legacybridge.facade.Stub.hit("GlStateManager.func_179118_c()V");
    }
    /** enableAlpha: today's shaders discard transparent pixels themselves */
    public static void func_179141_d() {}
    public static void func_179092_a(int p0, float p1) {
        legacybridge.facade.Stub.hit("GlStateManager.func_179092_a(IF)V");
    }
    /** enableLighting */
    public static void func_179145_e() { legacybridge.facade.client.LegacyRender.unlit = false; field_179158_b.field_179201_b = true; }
    /** disableLighting */
    public static void func_179140_f() { legacybridge.facade.client.LegacyRender.unlit = true; field_179158_b.field_179201_b = false; }
    public static void func_179132_a(boolean p0) {
        legacybridge.facade.Stub.hit("GlStateManager.func_179132_a(Z)V");
    }
    public static void func_179084_k() { legacybridge.facade.client.LegacyRender.blend = false; field_179157_e.field_179213_a.field_179201_b = false; }
    public static void func_179147_l() { legacybridge.facade.client.LegacyRender.blend = true; field_179157_e.field_179213_a.field_179201_b = true; }
    public static void func_179112_b(int p0, int p1) {
        field_179157_e.field_179211_b = p0; field_179157_e.field_179212_c = p1;
        legacybridge.facade.client.LegacyRender.additive = p1 == 1 || p1 == 0x8001 && legacybridge.facade.client.LegacyRender.whiteBlendColor; // blendFunc: only GL_ONE (or a white GL_CONSTANT_COLOR) is told apart
    }
    public static void func_187428_a(legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.SourceFactor p0, legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.DestFactor p1, legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.SourceFactor p2, legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.DestFactor p3) {
        legacybridge.facade.client.LegacyRender.additive = p1 != null && "ONE".equals(p1.name()); keepFunc(p1);
    }
    public static void func_179120_a(int p0, int p1, int p2, int p3) {
        field_179157_e.field_179211_b = p0; field_179157_e.field_179212_c = p1; field_179157_e.field_179209_d = p2; field_179157_e.field_179210_e = p3;
        legacybridge.facade.client.LegacyRender.additive = p1 == 1; // tryBlendFuncSeparate
    }
    private static void keepFunc(DestFactor to) { // only GL_ONE is told apart
        field_179157_e.field_179211_b = field_179157_e.field_179209_d = 770;
        field_179157_e.field_179212_c = field_179157_e.field_179210_e = to == DestFactor.ONE ? 1 : 771;
    }
    public static void func_187430_a(legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.FogMode p0) {
        // setFog: the fog fades by density, whichever curve the mod asks for
    }
    public static void func_179129_p() {
        legacybridge.facade.Stub.hit("GlStateManager.func_179129_p()V");
    }
    public static void func_179088_q() {
        legacybridge.facade.Stub.hit("GlStateManager.func_179088_q()V");
    }
    public static void func_179113_r() {
        legacybridge.facade.Stub.hit("GlStateManager.func_179113_r()V");
    }
    public static void func_179136_a(float p0, float p1) {
        legacybridge.facade.Stub.hit("GlStateManager.func_179136_a(FF)V");
    }
    public static void func_179115_u() {
        legacybridge.facade.Stub.hit("GlStateManager.func_179115_u()V");
    }
    public static void func_179134_v() {
        legacybridge.facade.Stub.hit("GlStateManager.func_179134_v()V");
    }
    public static void func_187422_a(legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.LogicOp p0) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187422_a(Lnet/minecraft/client/renderer/GlStateManager$LogicOp;)V");
    }
    /** enableTexture2D */
    public static void func_179098_w() { legacybridge.facade.client.LegacyRender.texture2d(true); }
    /** disableTexture2D */
    public static void func_179090_x() { legacybridge.facade.client.LegacyRender.texture2d(false); }
    /** generateTexture */
    public static int func_179146_y() { return legacybridge.facade.client.LegacyRender.genTexture(); }
    /** deleteTexture */
    public static void func_179150_h(int id) { legacybridge.facade.client.LegacyRender.deleteGl(id); }
    /** bindTexture */
    public static void func_179144_i(int id) { legacybridge.facade.client.LegacyRender.bindGl(id); }
    public static void func_187433_a(int p0, int p1, int p2, int p3, java.nio.IntBuffer p4) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187433_a(IIIILjava/nio/IntBuffer;)V");
    }
    public static void func_179103_j(int p0) {
        legacybridge.facade.Stub.hit("GlStateManager.func_179103_j(I)V");
    }
    public static void func_179091_B() {
        legacybridge.facade.Stub.hit("GlStateManager.func_179091_B()V");
    }
    public static void func_179101_C() {
        legacybridge.facade.Stub.hit("GlStateManager.func_179101_C()V");
    }
    /** pushMatrix */
    public static void func_179094_E() { if (legacybridge.facade.client.LegacyWorldRender.active()) { legacybridge.facade.client.LegacyWorldRender.push(); return; } var d = legacybridge.facade.client.LegacyRender.draw(); if (d != null) d.push(); }
    /** popMatrix */
    public static void func_179121_F() { if (legacybridge.facade.client.LegacyWorldRender.active()) { legacybridge.facade.client.LegacyWorldRender.pop(); return; } var d = legacybridge.facade.client.LegacyRender.draw(); if (d != null) d.pop(); }
    /** rotate (degrees about an axis). shortcut: no effect in a GUI (GuiDraw has no rotation); add when a window rotates something */
    public static void func_179114_b(float degrees, float x, float y, float z) { if (legacybridge.facade.client.LegacyWorldRender.active()) legacybridge.facade.client.LegacyWorldRender.rotate(degrees, x, y, z); }
    /** scale */
    public static void func_179152_a(float x, float y, float z) { if (legacybridge.facade.client.LegacyWorldRender.active()) { legacybridge.facade.client.LegacyWorldRender.scale(x, y, z); return; } var d = legacybridge.facade.client.LegacyRender.draw(); if (d != null) d.scale(x, y); }
    /** translate (z ignored: GUIs are flat) */
    public static void func_179109_b(float x, float y, float z) { if (legacybridge.facade.client.LegacyWorldRender.active()) { legacybridge.facade.client.LegacyWorldRender.translate(x, y, z); return; } var d = legacybridge.facade.client.LegacyRender.draw(); if (d != null) d.translate(x, y); }
    public static void func_179137_b(double x, double y, double z) { if (legacybridge.facade.client.LegacyWorldRender.active()) { legacybridge.facade.client.LegacyWorldRender.translate(x, y, z); return; } var d = legacybridge.facade.client.LegacyRender.draw(); if (d != null) d.translate(x, y); }
    /** color */
    public static void func_179131_c(float r, float g, float b, float a) { legacybridge.facade.client.LegacyRender.r = r; legacybridge.facade.client.LegacyRender.g = g; legacybridge.facade.client.LegacyRender.b = b; legacybridge.facade.client.LegacyRender.a = a; }
    /** glLineWidth */
    public static void func_187441_d(float p0) { legacybridge.facade.client.LegacyWorldRender.lineWidth = p0; }
    public static void func_187425_g(int p0, int p1) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187425_g(II)V");
    }
    public static void func_187413_a(int p0, int p1, int p2, int p3, int p4, int p5, java.nio.IntBuffer p6) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187413_a(IIIIIILjava/nio/IntBuffer;)V");
    }
    protected GlStateManager() {}
    public enum TexGen { S, T, R, Q }
    /** texgen*: shortcut: no fixed-function texture coordinate generation in the modern pipeline, so the end portal's swirl isn't drawn; no-ops */
    public static void func_179087_a(TexGen p0) {}
    public static void func_179100_b(TexGen p0) {}
    public static void func_179105_a(TexGen p0, int p1, java.nio.FloatBuffer p2) {}
    public static void func_179149_a(TexGen p0, int p1) {}

    public enum DestFactor {
        CONSTANT_ALPHA, CONSTANT_COLOR, DST_ALPHA, DST_COLOR, ONE, ONE_MINUS_CONSTANT_ALPHA, ONE_MINUS_CONSTANT_COLOR, ONE_MINUS_DST_ALPHA, ONE_MINUS_DST_COLOR, ONE_MINUS_SRC_ALPHA, ONE_MINUS_SRC_COLOR, SRC_ALPHA, SRC_COLOR, ZERO;
    }

    public enum FogMode {
        LINEAR, EXP, EXP2;
    }

    public enum LogicOp {
        AND, AND_INVERTED, AND_REVERSE, CLEAR, COPY, COPY_INVERTED, EQUIV, INVERT, NAND, NOOP, NOR, OR, OR_INVERTED, OR_REVERSE, SET, XOR;
    }

    public enum SourceFactor {
        CONSTANT_ALPHA, CONSTANT_COLOR, DST_ALPHA, DST_COLOR, ONE, ONE_MINUS_CONSTANT_ALPHA, ONE_MINUS_CONSTANT_COLOR, ONE_MINUS_DST_ALPHA, ONE_MINUS_DST_COLOR, ONE_MINUS_SRC_ALPHA, ONE_MINUS_SRC_COLOR, SRC_ALPHA, SRC_ALPHA_SATURATE, SRC_COLOR, ZERO;
    }
    // ---- added by tools/stubgen --merge
    /** disableDepth */
    public static void func_179097_i() { legacybridge.facade.client.LegacyRender.through = true; }
    /** enableDepth */
    public static void func_179126_j() { legacybridge.facade.client.LegacyRender.through = false; }
    public static void func_187401_a(legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.SourceFactor p0, legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.DestFactor p1) {
        legacybridge.facade.client.LegacyRender.additive = p1 != null && "ONE".equals(p1.name()); keepFunc(p1);
    }
    public static void func_179089_o() {
        legacybridge.facade.Stub.hit("GlStateManager.func_179089_o()V");
    }
    public static void func_187409_d(int p0, int p1) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187409_d(II)V");
    }
    /** setActiveTexture */
    public static void func_179138_g(int unit) { legacybridge.facade.client.LegacyRender.textureUnit(unit); }
    public static void func_179083_b(int p0, int p1, int p2, int p3) { legacybridge.facade.client.LegacyWorldRender.viewport(p0, p1, p2, p3); }
    public static void func_179086_m(int p0) { legacybridge.facade.client.LegacyWorldRender.clear(p0); }
    public static void func_179128_n(int p0) { legacybridge.facade.client.LegacyWorldRender.matrixMode(p0); }
    public static void func_179096_D() { legacybridge.facade.client.LegacyWorldRender.loadIdentity(); }
    public static void func_179111_a(int p0, java.nio.FloatBuffer p1) {
        legacybridge.facade.Stub.hit("GlStateManager.func_179111_a(ILjava/nio/FloatBuffer;)V");
    }
    public static void func_179139_a(double x, double y, double z) { if (legacybridge.facade.client.LegacyWorldRender.active()) { legacybridge.facade.client.LegacyWorldRender.scale(x, y, z); return; } var d = legacybridge.facade.client.LegacyRender.draw(); if (d != null) d.scale(x, y); }
    public static void func_179124_c(float r, float g, float b) { func_179131_c(r, g, b, 1F); }
    public static void func_187405_c(int p0, int p1, int p2, int p3) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187405_c(IIII)V");
    }
    public static void func_187420_d(int p0, int p1, int p2, int p3) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187420_d(IIII)V");
    }
    public static void func_187406_e(int p0, int p1, int p2, int p3) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187406_e(IIII)V");
    }
    public static void func_187429_p(int p0) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187429_p(I)V");
    }
    public static void func_187410_q(int p0) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187410_q(I)V");
    }
    /** callList */
    public static void func_179148_o(int p0) { legacybridge.facade.client.LegacyWorldRender.callList(p0); }
    /** glNewList */
    public static void func_187423_f(int p0, int p1) { legacybridge.facade.client.LegacyWorldRender.newList(p0, p1); }
    public static int func_187442_t(int p0) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187442_t(I)I");
        return 0;
    }
    public static void func_187445_a(int p0, java.nio.IntBuffer p1) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187445_a(ILjava/nio/IntBuffer;)V");
    }
    // ---- added by tools/stubgen --merge
    public static void func_179108_z() {
        legacybridge.facade.Stub.hit("GlStateManager.func_179108_z()V");
    }
    public static void func_179133_A() {
        legacybridge.facade.Stub.hit("GlStateManager.func_179133_A()V");
    }
    // ---- added by tools/stubgen --merge
    public static void func_179135_a(boolean p0, boolean p1, boolean p2, boolean p3) {
        legacybridge.facade.client.LegacyRender.colorOff = !(p0 || p1 || p2);
    }
    // ---- added by tools/stubgen --merge
    public static void func_179142_g() {
        legacybridge.facade.Stub.hit("GlStateManager.func_179142_g()V");
    }
    public static void func_179119_h() {
        legacybridge.facade.Stub.hit("GlStateManager.func_179119_h()V");
    }
    public static void func_187431_e(int p0) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187431_e(I)V");
    }
    public static void func_187417_n() {
        legacybridge.facade.Stub.hit("GlStateManager.func_187417_n()V");
    }
    // ---- added by tools/stubgen --merge
    // the state as 1.12.2 kept it, for mods that save and restore it (CodeChickenLib); lighting and blending follow the calls, the rest stays at 1.12.2's defaults
    public static legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.AlphaState field_179160_a = new AlphaState();
    public static legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.BooleanState field_179158_b = new BooleanState();
    public static legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.BlendState field_179157_e = new BlendState();
    public static legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.DepthState field_179154_f = new DepthState();
    public static legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.CullState field_179167_h = new CullState();
    public static legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.BooleanState field_179172_r = new BooleanState();
    public static void func_179143_c(int p0) {
        legacybridge.facade.Stub.hit("GlStateManager.func_179143_c(I)V");
    }
    /** enableFog */
    public static void func_179127_m() { legacybridge.facade.client.LegacyRender.noFog = false; }
    /** disableFog */
    public static void func_179106_n() { legacybridge.facade.client.LegacyRender.noFog = true; }
    public static void func_187407_a(legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.CullFace p0) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187407_a(Lnet/minecraft/client/renderer/GlStateManager$CullFace;)V");
    }
    public static void func_179107_e(int p0) {
        legacybridge.facade.Stub.hit("GlStateManager.func_179107_e(I)V");
    }
    public static void func_187421_b(int p0, int p1, int p2) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187421_b(III)V");
    }
    public static void func_179082_a(float p0, float p1, float p2, float p3) {
        legacybridge.facade.Stub.hit("GlStateManager.func_179082_a(FFFF)V");
    }
    public static void func_179130_a(double p0, double p1, double p2, double p3, double p4, double p5) { legacybridge.facade.client.LegacyWorldRender.ortho(p0, p1, p2, p3, p4, p5); }
    public static void func_179110_a(java.nio.FloatBuffer p0) {
        legacybridge.facade.Stub.hit("GlStateManager.func_179110_a(Ljava/nio/FloatBuffer;)V");
    }
    public static void func_187435_e(float p0, float p1, float p2) { legacybridge.v1122.org.lwjgl.opengl.GL11.glVertex3d(p0, p1, p2); }
    /** resetColor: the next colour is set whatever it was; the drawing colour here is always the real one */
    public static void func_179117_G() {}
    public static void func_187447_r(int p0) { legacybridge.v1122.org.lwjgl.opengl.GL11.glBegin(p0); }
    public static void func_187437_J() { legacybridge.v1122.org.lwjgl.opengl.GL11.glEnd(); }
    public static class AlphaState {
        public legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.BooleanState field_179208_a = new BooleanState(true);
        public int field_179206_b = 516;
        public float field_179207_c = 0.1F;
        protected AlphaState() {}
    }
    public static class BlendState {
        public legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.BooleanState field_179213_a = new BooleanState(false);
        public int field_179211_b = 1;
        public int field_179212_c;
        public int field_179209_d = 1;
        public int field_179210_e;
        protected BlendState() {}
    }
    public static class BooleanState {
        public boolean field_179201_b;
        protected BooleanState() {}
        private BooleanState(boolean on) { field_179201_b = on; }
    }
    public enum CullFace {
        FRONT, BACK, FRONT_AND_BACK;
    }
    public static class CullState {
        public legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.BooleanState field_179054_a = new BooleanState(true);
        public int field_179053_b = 1029;
        protected CullState() {}
    }
    public static class DepthState {
        public legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.BooleanState field_179052_a = new BooleanState(true);
        public boolean field_179050_b = true;
        public int field_179051_c = 513;
        protected DepthState() {}
    }
    // ---- added by tools/stubgen --merge
    public static void func_187443_a(int p0, int p1, int p2, int p3, int p4, int p5, int p6, int p7) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187443_a(IIIIIIII)V");
    }
    // ---- added by tools/stubgen --merge
    public static void func_187448_b(int p0, int p1, java.nio.FloatBuffer p2) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187448_b(IILjava/nio/FloatBuffer;)V");
    }
    public static void func_187399_a(int p0, int p1, int p2) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187399_a(III)V");
    }
    // ---- added by tools/stubgen --merge
    public static void func_187432_a(float p0, float p1, float p2) {
        legacybridge.facade.Stub.hit("GlStateManager.func_187432_a(FFF)V");
    }
    /** glEndList */
    public static void func_187415_K() { legacybridge.facade.client.LegacyWorldRender.endList(); }
}
