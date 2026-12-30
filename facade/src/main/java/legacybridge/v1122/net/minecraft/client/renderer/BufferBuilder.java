// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BufferBuilder {
    /** begin */
    /** isDrawing (mods read it by reflection) */
    public boolean field_179010_r;
    public void func_181668_a(int mode, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format) { field_179010_r = true; drawMode = mode; this.format = format; func_178965_a(); if (records) { recorded = new int[256]; vertexCount = 0; return; } if (legacybridge.facade.client.LegacyWorldRender.active()) legacybridge.facade.client.LegacyWorldRender.bufBegin(mode); else legacybridge.facade.client.LegacyRender.begin(mode); }
    /** tex */
    public legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder func_187315_a(double u, double v) { if (records) return put(Usage.UV, 0, Float.floatToRawIntBits((float) u), Float.floatToRawIntBits((float) v)); if (legacybridge.facade.client.LegacyWorldRender.active()) legacybridge.facade.client.LegacyWorldRender.bufTex(u, v); else legacybridge.facade.client.LegacyRender.tex(u, v); return this; }
    /** color */
    public legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder func_181669_b(int r, int g, int b, int a) { if (records) return put(Usage.COLOR, 0, (a & 255) << 24 | (b & 255) << 16 | (g & 255) << 8 | r & 255); if (legacybridge.facade.client.LegacyWorldRender.active()) legacybridge.facade.client.LegacyWorldRender.bufColor(r, g, b, a); else legacybridge.facade.client.LegacyRender.vertexColor(r, g, b, a); return this; }
    /** endVertex */
    public void func_181675_d() { if (records) { keep(); return; } if (legacybridge.facade.client.LegacyWorldRender.active()) legacybridge.facade.client.LegacyWorldRender.bufEnd(); else legacybridge.facade.client.LegacyRender.endVertex(); }
    /** pos */
    public legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder func_181662_b(double x, double y, double z) { if (records) return put(Usage.POSITION, 0, Float.floatToRawIntBits((float) (x + dx)), Float.floatToRawIntBits((float) (y + dy)), Float.floatToRawIntBits((float) (z + dz))); if (legacybridge.facade.client.LegacyWorldRender.active()) legacybridge.facade.client.LegacyWorldRender.bufPos(x, y, z); else legacybridge.facade.client.LegacyRender.pos(x, y); return this; }
    /** setTranslation */
    public void func_178969_c(double x, double y, double z) { if (records) { dx = x; dy = y; dz = z; return; } legacybridge.facade.client.LegacyWorldRender.setTranslation(x, y, z); }
    protected BufferBuilder() { records = false; }
    /** A mod's own subclass (CodeChickenLib's BakingVertexBuffer) reads its vertices back to make quads, so it keeps them itself, apart from the screen and world drawing. */
    public BufferBuilder(int p0) { records = getClass() != BufferBuilder.class; }
    private final boolean records;
    private int[] recorded, vertex;
    private int vertexCount;
    private double dx, dy, dz;
    private enum Usage { POSITION, COLOR, UV, NORMAL }
    /** The words of one attribute of the vertex being built, at its place in the format (every 1.12.2 format aligns them to ints). */
    private BufferBuilder put(Usage usage, int index, int... words) {
        if (vertex == null) vertex = new int[format.func_177338_f() / 4];
        for (int i = 0; i < format.func_177345_h(); i++) {
            var e = format.func_177348_c(i);
            if (!e.func_177375_c().name().equals(usage.name()) || e.func_177369_e() != index) continue;
            int at = format.func_181720_d(i) / 4;
            System.arraycopy(words, 0, vertex, at, Math.min(words.length, (e.func_177368_f() + 3) / 4));
        }
        return this;
    }
    private void keep() {
        int stride = format.func_177338_f() / 4;
        if (vertex == null) vertex = new int[stride];
        while ((vertexCount + 1) * stride > recorded.length) recorded = java.util.Arrays.copyOf(recorded, recorded.length * 2);
        System.arraycopy(vertex, 0, recorded, vertexCount++ * stride, stride);
        vertex = null;
    }
    private int drawMode;
    private legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format;
    /** reset: the next begin starts afresh (getByteBuffer may still be asked first, as 1.12.2's VBO upload does) */
    public void func_178965_a() { }
    /** lightmap: (sky, block) for world quads; no meaning in a GUI */
    public legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder func_187314_a(int sky, int block) { if (records) return put(Usage.UV, 1, (sky & 0xFFFF) << 16 | (block & 0xFFFF)); if (legacybridge.facade.client.LegacyWorldRender.active()) legacybridge.facade.client.LegacyWorldRender.bufLight(sky, block); return this; }
    public legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder func_181666_a(float r, float g, float b, float a) { return func_181669_b((int) (r * 255), (int) (g * 255), (int) (b * 255), (int) (a * 255)); }
    /** normal */
    public legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder func_181663_c(float p0, float p1, float p2) { if (records) return put(Usage.NORMAL, 0, (int) (p0 * 127) & 255 | ((int) (p1 * 127) & 255) << 8 | ((int) (p2 * 127) & 255) << 16); return this; }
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
    public legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder.State func_181672_a() { // getVertexState
        var state = new State();
        if (records && format != null) { state.data = java.util.Arrays.copyOf(recorded, vertexCount * (format.func_177338_f() / 4)); state.format = format; }
        return state;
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
    /** A baked quad's corners, moved, its colours times that one (ARGB); its own light if it carries any, else this (packed sky << 16 | block; -1: the drawing's). */
    public void legacyBridgeQuad(legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad quad, double dx, double dy, double dz, int argb, int light) {
        int[] d = quad.func_178209_a();
        int stride = d.length / 4, own = quad.getFormat() == legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats.field_176600_a ? 6 : -1; // both quad formats start with position, colour and texture
        for (int v = 0; v < d.length; v += stride) {
            int c = d[v + 3]; // ABGR
            func_181662_b(Float.intBitsToFloat(d[v]) + dx, Float.intBitsToFloat(d[v + 1]) + dy, Float.intBitsToFloat(d[v + 2]) + dz);
            func_181669_b((c & 255) * (argb >> 16 & 255) / 255, (c >> 8 & 255) * (argb >> 8 & 255) / 255, (c >> 16 & 255) * (argb & 255) / 255, (c >>> 24) * (argb >>> 24) / 255);
            func_187315_a(Float.intBitsToFloat(d[v + 4]), Float.intBitsToFloat(d[v + 5]));
            int lit = own > 0 && d[v + own] != 0 ? d[v + own] : light;
            if (lit != -1) func_187314_a(lit >> 16 & 0xFFFF, lit & 0xFFFF);
            func_181675_d();
        }
    }
    /**
     * addVertexData: raw ints in the current format's layout (a BakedQuad's data, as CodeChickenLib's CCRenderState writes them), walked by the
     * format's element offsets. shortcut: world drawing only; a screen (no capture) ignores it. Upgrade when a mod pushes baked quads into a GUI.
     */
    public void func_178981_a(int[] data) {
        if (format == null || data == null) return;
        int stride = format.func_177338_f() / 4;
        if (stride == 0) return;
        if (records) { for (int base = 0; base + stride <= data.length; base += stride) { vertex = java.util.Arrays.copyOfRange(data, base, base + stride); keep(); } return; }
        if (!legacyBridgeTakes()) return;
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
    public int func_178989_h() { // getVertexCount
        return vertexCount;
    }
    /** getDrawMode */
    public int func_178979_i() { return drawMode; }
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
    boolean legacyBridgeTakes() { return legacybridge.facade.client.LegacyWorldRender.active(); }

    /** The buffer a block is drawn into for the terrain: it keeps its own corners, as chunks are built on several threads. */
    public static final class LegacyBridgeTerrain extends BufferBuilder {
        /** One corner: place, texture place in the atlas, colour (ARGB). shortcut: its own light is not kept, the game lights the block; add it when a mod's glowing part looks dark. */
        public record Corner(float x, float y, float z, float u, float v, int argb) {}
        /** Four in a row are one quad. */
        public final java.util.List<Corner> corners = new java.util.ArrayList<>();
        private double dx, dy, dz, x, y, z;
        private float u, v;
        private int argb = -1;
        public LegacyBridgeTerrain() { func_181668_a(7, legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats.field_176600_a); }
        @Override boolean legacyBridgeTakes() { return true; }
        @Override public void func_181668_a(int mode, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format) { field_179010_r = true; super.drawMode = mode; super.format = format; }
        @Override public void func_178969_c(double x, double y, double z) { dx = x; dy = y; dz = z; }
        @Override public BufferBuilder func_181662_b(double x, double y, double z) { this.x = x + dx; this.y = y + dy; this.z = z + dz; return this; }
        @Override public BufferBuilder func_187315_a(double u, double v) { this.u = (float) u; this.v = (float) v; return this; }
        @Override public BufferBuilder func_181669_b(int r, int g, int b, int a) { argb = (a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | b & 255; return this; }
        @Override public BufferBuilder func_187314_a(int sky, int block) { return this; }
        @Override public void func_181675_d() { corners.add(new Corner((float) x, (float) y, (float) z, u, v, argb)); argb = -1; }
    }
    public static class State {
        private int[] data = new int[0];
        private legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format;
        public int[] func_179013_a() {
            return data;
        }
        public legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat func_179016_d() {
            return format;
        }
        protected State() {}
    }
}
