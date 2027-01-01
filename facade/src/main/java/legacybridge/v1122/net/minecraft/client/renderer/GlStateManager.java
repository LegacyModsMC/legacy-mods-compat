package legacybridge.v1122.net.minecraft.client.renderer;

import legacybridge.facade.Stub;
import legacybridge.facade.client.LegacyRender;
import legacybridge.facade.client.LegacyWorldRender;
import legacybridge.v1122.org.lwjgl.opengl.GL11;

public class GlStateManager {
    /** pushAttrib */
    public static void func_179123_a() { LegacyRender.pushAttrib(); }
    /** popAttrib */
    public static void func_179099_b() { LegacyRender.popAttrib(); }
    /** enableAlpha: today's shaders discard transparent pixels themselves */
    public static void func_179141_d() {}
    /** enableLighting */
    public static void func_179145_e() { LegacyRender.unlit = false; field_179158_b.field_179201_b = true; }
    /** disableLighting */
    public static void func_179140_f() { LegacyRender.unlit = true; field_179158_b.field_179201_b = false; }
    public static void func_179132_a(boolean p0) {
        Stub.hit("GlStateManager.func_179132_a(Z)V");
    }
    public static void func_179084_k() { LegacyRender.blend = false; field_179157_e.field_179213_a.field_179201_b = false; }
    public static void func_179147_l() { LegacyRender.blend = true; field_179157_e.field_179213_a.field_179201_b = true; }
    public static void func_179112_b(int p0, int p1) {
        field_179157_e.field_179211_b = p0; field_179157_e.field_179212_c = p1;
        LegacyRender.additive = p1 == 1 || p1 == 0x8001 && LegacyRender.whiteBlendColor; // blendFunc: only GL_ONE (or a white GL_CONSTANT_COLOR) is told apart
    }
    public static void func_187428_a(GlStateManager.SourceFactor p0, GlStateManager.DestFactor p1, GlStateManager.SourceFactor p2, GlStateManager.DestFactor p3) {
        LegacyRender.additive = p1 != null && "ONE".equals(p1.name()); keepFunc(p1);
    }
    public static void func_179120_a(int p0, int p1, int p2, int p3) {
        field_179157_e.field_179211_b = p0; field_179157_e.field_179212_c = p1; field_179157_e.field_179209_d = p2; field_179157_e.field_179210_e = p3;
        LegacyRender.additive = p1 == 1; // tryBlendFuncSeparate
    }
    private static void keepFunc(DestFactor to) { // only GL_ONE is told apart
        field_179157_e.field_179211_b = field_179157_e.field_179209_d = 770;
        field_179157_e.field_179212_c = field_179157_e.field_179210_e = to == DestFactor.ONE ? 1 : 771;
    }
    public static void func_187430_a(GlStateManager.FogMode p0) {
        // setFog: the fog fades by density, whichever curve the mod asks for
    }
    public static void func_179129_p() {
        Stub.hit("GlStateManager.func_179129_p()V");
    }
    /** enableTexture2D */
    public static void func_179098_w() { LegacyRender.texture2d(true); }
    /** disableTexture2D */
    public static void func_179090_x() { LegacyRender.texture2d(false); }
    /** generateTexture */
    public static int func_179146_y() { return LegacyRender.genTexture(); }
    /** deleteTexture */
    public static void func_179150_h(int id) { LegacyRender.deleteGl(id); }
    /** bindTexture */
    public static void func_179144_i(int id) { LegacyRender.bindGl(id); }
    public static void func_179091_B() {
        Stub.hit("GlStateManager.func_179091_B()V");
    }
    public static void func_179101_C() {
        Stub.hit("GlStateManager.func_179101_C()V");
    }
    /** pushMatrix */
    public static void func_179094_E() { if (LegacyWorldRender.active()) { LegacyWorldRender.push(); return; } var d = LegacyRender.draw(); if (d != null) d.push(); }
    /** popMatrix */
    public static void func_179121_F() { if (LegacyWorldRender.active()) { LegacyWorldRender.pop(); return; } var d = LegacyRender.draw(); if (d != null) d.pop(); }
    /** rotate (degrees about an axis). shortcut: no effect in a GUI (GuiDraw has no rotation); add when a window rotates something */
    public static void func_179114_b(float degrees, float x, float y, float z) { if (LegacyWorldRender.active()) LegacyWorldRender.rotate(degrees, x, y, z); }
    /** scale */
    public static void func_179152_a(float x, float y, float z) { if (LegacyWorldRender.active()) { LegacyWorldRender.scale(x, y, z); return; } var d = LegacyRender.draw(); if (d != null) d.scale(x, y); }
    /** translate (z ignored: GUIs are flat) */
    public static void func_179109_b(float x, float y, float z) { if (LegacyWorldRender.active()) { LegacyWorldRender.translate(x, y, z); return; } var d = LegacyRender.draw(); if (d != null) d.translate(x, y); }
    public static void func_179137_b(double x, double y, double z) { if (LegacyWorldRender.active()) { LegacyWorldRender.translate(x, y, z); return; } var d = LegacyRender.draw(); if (d != null) d.translate(x, y); }
    /** color */
    public static void func_179131_c(float r, float g, float b, float a) { LegacyRender.r = r; LegacyRender.g = g; LegacyRender.b = b; LegacyRender.a = a; }
    /** glLineWidth */
    public static void func_187441_d(float p0) { LegacyWorldRender.lineWidth = p0; }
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
    /** disableDepth */
    public static void func_179097_i() { LegacyRender.through = true; }
    /** enableDepth */
    public static void func_179126_j() { LegacyRender.through = false; }
    public static void func_187401_a(GlStateManager.SourceFactor p0, GlStateManager.DestFactor p1) {
        LegacyRender.additive = p1 != null && "ONE".equals(p1.name()); keepFunc(p1);
    }
    public static void func_179089_o() {
        Stub.hit("GlStateManager.func_179089_o()V");
    }
    /** setActiveTexture */
    public static void func_179138_g(int unit) { LegacyRender.textureUnit(unit); }
    public static void func_179083_b(int p0, int p1, int p2, int p3) { LegacyWorldRender.viewport(p0, p1, p2, p3); }
    public static void func_179086_m(int p0) { LegacyWorldRender.clear(p0); }
    public static void func_179128_n(int p0) { LegacyWorldRender.matrixMode(p0); }
    public static void func_179096_D() { LegacyWorldRender.loadIdentity(); }
    public static void func_179139_a(double x, double y, double z) { if (LegacyWorldRender.active()) { LegacyWorldRender.scale(x, y, z); return; } var d = LegacyRender.draw(); if (d != null) d.scale(x, y); }
    public static void func_179124_c(float r, float g, float b) { func_179131_c(r, g, b, 1F); }
    /** callList */
    public static void func_179148_o(int p0) { LegacyWorldRender.callList(p0); }
    /** glNewList */
    public static void func_187423_f(int p0, int p1) { LegacyWorldRender.newList(p0, p1); }
    public static void func_179108_z() {
        Stub.hit("GlStateManager.func_179108_z()V");
    }
    public static void func_179133_A() {
        Stub.hit("GlStateManager.func_179133_A()V");
    }
    public static void func_179135_a(boolean p0, boolean p1, boolean p2, boolean p3) {
        LegacyRender.colorOff = !(p0 || p1 || p2);
    }
    // the state as 1.12.2 kept it, for mods that save and restore it (CodeChickenLib); lighting and blending follow the calls, the rest stays at 1.12.2's defaults
    public static GlStateManager.AlphaState field_179160_a = new AlphaState();
    public static GlStateManager.BooleanState field_179158_b = new BooleanState();
    public static GlStateManager.BlendState field_179157_e = new BlendState();
    public static GlStateManager.DepthState field_179154_f = new DepthState();
    public static GlStateManager.CullState field_179167_h = new CullState();
    public static GlStateManager.BooleanState field_179172_r = new BooleanState();
    /** enableFog */
    public static void func_179127_m() { LegacyRender.noFog = false; }
    /** disableFog */
    public static void func_179106_n() { LegacyRender.noFog = true; }
    public static void func_179130_a(double p0, double p1, double p2, double p3, double p4, double p5) { LegacyWorldRender.ortho(p0, p1, p2, p3, p4, p5); }
    public static void func_187435_e(float p0, float p1, float p2) { GL11.glVertex3d(p0, p1, p2); }
    /** resetColor: the next colour is set whatever it was; the drawing colour here is always the real one */
    public static void func_179117_G() {}
    public static void func_187447_r(int p0) { GL11.glBegin(p0); }
    public static void func_187437_J() { GL11.glEnd(); }
    public static class AlphaState {
        public GlStateManager.BooleanState field_179208_a = new BooleanState(true);
        public int field_179206_b = 516;
        public float field_179207_c = 0.1F;
        protected AlphaState() {}
    }
    public static class BlendState {
        public GlStateManager.BooleanState field_179213_a = new BooleanState(false);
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
        public GlStateManager.BooleanState field_179054_a = new BooleanState(true);
        public int field_179053_b = 1029;
        protected CullState() {}
    }
    public static class DepthState {
        public GlStateManager.BooleanState field_179052_a = new BooleanState(true);
        public boolean field_179050_b = true;
        public int field_179051_c = 513;
        protected DepthState() {}
    }
    /** glEndList */
    public static void func_187415_K() { LegacyWorldRender.endList(); }
}
