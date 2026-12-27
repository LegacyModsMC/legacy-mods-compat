// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BufferBuilder {
    /** begin */
    /** isDrawing (mods read it by reflection) */
    public boolean field_179010_r;
    public void func_181668_a(int mode, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format) { field_179010_r = true; this.format = format; if (legacybridge.facade.client.LegacyWorldRender.active()) legacybridge.facade.client.LegacyWorldRender.bufBegin(mode); else legacybridge.facade.client.LegacyRender.begin(mode); }
    /** tex */
    public legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder func_187315_a(double u, double v) { if (legacybridge.facade.client.LegacyWorldRender.active()) legacybridge.facade.client.LegacyWorldRender.bufTex(u, v); else legacybridge.facade.client.LegacyRender.tex(u, v); return this; }
    /** color */
    public legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder func_181669_b(int r, int g, int b, int a) { if (legacybridge.facade.client.LegacyWorldRender.active()) legacybridge.facade.client.LegacyWorldRender.bufColor(r, g, b, a); else legacybridge.facade.client.LegacyRender.vertexColor(r, g, b, a); return this; }
    /** endVertex */
    public void func_181675_d() { if (legacybridge.facade.client.LegacyWorldRender.active()) legacybridge.facade.client.LegacyWorldRender.bufEnd(); else legacybridge.facade.client.LegacyRender.endVertex(); }
    /** pos */
    public legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder func_181662_b(double x, double y, double z) { if (legacybridge.facade.client.LegacyWorldRender.active()) legacybridge.facade.client.LegacyWorldRender.bufPos(x, y, z); else legacybridge.facade.client.LegacyRender.pos(x, y); return this; }
    /** setTranslation */
    public void func_178969_c(double x, double y, double z) { legacybridge.facade.client.LegacyWorldRender.setTranslation(x, y, z); }
    protected BufferBuilder() {}
    // ---- added by tools/stubgen --merge
    public BufferBuilder(int p0) {}
    private legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format;
    /** reset: the next begin starts afresh (getByteBuffer may still be asked first, as 1.12.2's VBO upload does) */
    public void func_178965_a() { }
    /** lightmap: (sky, block) for world quads; no meaning in a GUI */
    public legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder func_187314_a(int sky, int block) { if (legacybridge.facade.client.LegacyWorldRender.active()) legacybridge.facade.client.LegacyWorldRender.bufLight(sky, block); return this; }
    public legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder func_181666_a(float r, float g, float b, float a) { return func_181669_b((int) (r * 255), (int) (g * 255), (int) (b * 255), (int) (a * 255)); }
    /** normal */
    public legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder func_181663_c(float p0, float p1, float p2) { return this; }
    /** finishDrawing: Tessellator.draw draws */
    public void func_178977_d() { field_179010_r = false; }
    /** getByteBuffer: in world drawing, a token for what was built (for a VertexBuffer); the bytes themselves aren't kept. shortcut: GUI drawing has none; add if a mod uploads a VBO for a screen. */
    public java.nio.ByteBuffer func_178966_f() { return legacybridge.facade.client.LegacyWorldRender.active() ? legacybridge.facade.client.LegacyWorldRender.bufSnapshot() : null; }
    /** getVertexFormat */
    public legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat func_178973_g() { return format; }
    // ---- added by tools/stubgen --merge
    public void func_178962_a(int p0, int p1, int p2, int p3) {
        legacybridge.facade.Stub.hit("BufferBuilder.func_178962_a(IIII)V");
    }
    public void func_78914_f() {
        legacybridge.facade.Stub.hit("BufferBuilder.func_78914_f()V");
    }
    // ---- added by tools/stubgen --merge
    public void func_181674_a(float p0, float p1, float p2) {
        legacybridge.facade.Stub.hit("BufferBuilder.func_181674_a(FFF)V");
    }
    public legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder.State func_181672_a() {
        legacybridge.facade.Stub.hit("BufferBuilder.func_181672_a()Lnet/minecraft/client/renderer/BufferBuilder$State;");
        return null;
    }
    public void func_178993_a(legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder.State p0) {
        legacybridge.facade.Stub.hit("BufferBuilder.func_178993_a(Lnet/minecraft/client/renderer/BufferBuilder$State;)V");
    }
    public void func_178987_a(double p0, double p1, double p2) {
        legacybridge.facade.Stub.hit("BufferBuilder.func_178987_a(DDD)V");
    }
    public int func_78909_a(int p0) {
        legacybridge.facade.Stub.hit("BufferBuilder.func_78909_a(I)I");
        return 0;
    }
    public void func_178978_a(float p0, float p1, float p2, int p3) {
        legacybridge.facade.Stub.hit("BufferBuilder.func_178978_a(FFFI)V");
    }
    public void func_178994_b(float p0, float p1, float p2, int p3) {
        legacybridge.facade.Stub.hit("BufferBuilder.func_178994_b(FFFI)V");
    }
    /**
     * addVertexData: raw ints in the current format's layout (a BakedQuad's data, as CodeChickenLib's CCRenderState writes them), walked by the
     * format's element offsets. shortcut: world drawing only; a screen (no capture) ignores it. Upgrade when a mod pushes baked quads into a GUI.
     */
    public void func_178981_a(int[] data) {
        if (!legacybridge.facade.client.LegacyWorldRender.active() || format == null || data == null) return;
        int stride = format.func_177338_f() / 4;
        if (stride == 0) return;
        for (int base = 0; base + stride <= data.length; base += stride) {
            for (int i = 0; i < format.func_177345_h(); i++) {
                var e = format.func_177348_c(i);
                int at = base + format.func_181720_d(i) / 4;
                switch (e.func_177375_c()) {
                    case POSITION -> func_181662_b(Float.intBitsToFloat(data[at]), Float.intBitsToFloat(data[at + 1]), Float.intBitsToFloat(data[at + 2]));
                    case COLOR -> { int c = data[at]; func_181669_b(c & 255, c >> 8 & 255, c >> 16 & 255, c >>> 24); } // packed ABGR as 1.12.2
                    case UV -> {
                        if (e.func_177369_e() == 0) func_187315_a(Float.intBitsToFloat(data[at]), Float.intBitsToFloat(data[at + 1]));
                        else func_187314_a(data[at] >> 16 & 0xFFFF, data[at] & 0xFFFF); // lightmap: sky in the high half
                    }
                    default -> { }
                }
            }
            func_181675_d();
        }
    }
    public void func_178975_e(float p0, float p1, float p2) {
        legacybridge.facade.Stub.hit("BufferBuilder.func_178975_e(FFF)V");
    }
    /** nextVertexFormatElement: nothing to advance, the capture keeps one vertex at a time */
    public void func_181667_k() { }
    public int func_178989_h() {
        legacybridge.facade.Stub.hit("BufferBuilder.func_178989_h()I");
        return 0;
    }
    public int func_178979_i() {
        legacybridge.facade.Stub.hit("BufferBuilder.func_178979_i()I");
        return 0;
    }
    public void func_178968_d(int p0) {
        legacybridge.facade.Stub.hit("BufferBuilder.func_178968_d(I)V");
    }
    public void func_178990_f(float p0, float p1, float p2) {
        legacybridge.facade.Stub.hit("BufferBuilder.func_178990_f(FFF)V");
    }
    public void putColorRGBA(int p0, int p1, int p2, int p3, int p4) {
        legacybridge.facade.Stub.hit("BufferBuilder.putColorRGBA(IIIII)V");
    }
    /** isColorDisabled: only BufferBuilder.noColor() sets it, and nothing here honours that, so colours are always used */
    public boolean isColorDisabled() { return false; }
    public static class State {
        public int[] func_179013_a() {
            legacybridge.facade.Stub.hit("BufferBuilder$State.func_179013_a()[I");
            return null;
        }
        public legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat func_179016_d() {
            legacybridge.facade.Stub.hit("BufferBuilder$State.func_179016_d()Lnet/minecraft/client/renderer/vertex/VertexFormat;");
            return null;
        }
        protected State() {}
    }
}
