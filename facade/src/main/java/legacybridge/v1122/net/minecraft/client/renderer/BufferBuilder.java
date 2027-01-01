package legacybridge.v1122.net.minecraft.client.renderer;

import java.util.Arrays;
import legacybridge.facade.client.LegacyRender;
import legacybridge.facade.client.LegacyWorldRender;
import legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat;

public class BufferBuilder {
    /** begin */
    /** isDrawing (mods read it by reflection) */
    public boolean field_179010_r;
    public void func_181668_a(int mode, VertexFormat format) { field_179010_r = true; drawMode = mode; this.format = format; func_178965_a(); if (records) { recorded = new int[256]; vertexCount = 0; return; } if (LegacyWorldRender.active()) LegacyWorldRender.bufBegin(mode); else LegacyRender.begin(mode); }
    /** tex */
    public BufferBuilder func_187315_a(double u, double v) { if (records) return put(Usage.UV, 0, Float.floatToRawIntBits((float) u), Float.floatToRawIntBits((float) v)); if (LegacyWorldRender.active()) LegacyWorldRender.bufTex(u, v); else LegacyRender.tex(u, v); return this; }
    /** color */
    public BufferBuilder func_181669_b(int r, int g, int b, int a) { if (records) return put(Usage.COLOR, 0, (a & 255) << 24 | (b & 255) << 16 | (g & 255) << 8 | r & 255); if (LegacyWorldRender.active()) LegacyWorldRender.bufColor(r, g, b, a); else LegacyRender.vertexColor(r, g, b, a); return this; }
    /** endVertex */
    public void func_181675_d() { if (records) { keep(); return; } if (LegacyWorldRender.active()) LegacyWorldRender.bufEnd(); else LegacyRender.endVertex(); }
    /** pos */
    public BufferBuilder func_181662_b(double x, double y, double z) { if (records) return put(Usage.POSITION, 0, Float.floatToRawIntBits((float) (x + dx)), Float.floatToRawIntBits((float) (y + dy)), Float.floatToRawIntBits((float) (z + dz))); if (LegacyWorldRender.active()) LegacyWorldRender.bufPos(x, y, z); else LegacyRender.pos(x, y); return this; }
    /** setTranslation */
    public void func_178969_c(double x, double y, double z) { if (records) { dx = x; dy = y; dz = z; return; } LegacyWorldRender.setTranslation(x, y, z); }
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
        while ((vertexCount + 1) * stride > recorded.length) recorded = Arrays.copyOf(recorded, recorded.length * 2);
        System.arraycopy(vertex, 0, recorded, vertexCount++ * stride, stride);
        vertex = null;
    }
    private int drawMode;
    private VertexFormat format;
    /** reset: the next begin starts afresh (getByteBuffer may still be asked first, as 1.12.2's VBO upload does) */
    public void func_178965_a() { }
    /** lightmap: (sky, block) for world quads; no meaning in a GUI */
    public BufferBuilder func_187314_a(int sky, int block) { if (records) return put(Usage.UV, 1, (sky & 0xFFFF) << 16 | (block & 0xFFFF)); if (LegacyWorldRender.active()) LegacyWorldRender.bufLight(sky, block); return this; }
    public BufferBuilder func_181666_a(float r, float g, float b, float a) { return func_181669_b((int) (r * 255), (int) (g * 255), (int) (b * 255), (int) (a * 255)); }
    /** normal */
    public BufferBuilder func_181663_c(float p0, float p1, float p2) { if (records) return put(Usage.NORMAL, 0, (int) (p0 * 127) & 255 | ((int) (p1 * 127) & 255) << 8 | ((int) (p2 * 127) & 255) << 16); return this; }
    /** finishDrawing: Tessellator.draw draws */
    public void func_178977_d() { field_179010_r = false; }
    /** getByteBuffer: in world drawing, a token for what was built (for a VertexBuffer); the bytes themselves aren't kept. shortcut: GUI drawing has none; add if a mod uploads a VBO for a screen. */
    public java.nio.ByteBuffer func_178966_f() { return LegacyWorldRender.active() ? LegacyWorldRender.bufSnapshot() : null; }
    /** getVertexFormat */
    public VertexFormat func_178973_g() { return format; }
    public BufferBuilder.State func_181672_a() { // getVertexState
        var state = new State();
        if (records && format != null) { state.data = Arrays.copyOf(recorded, vertexCount * (format.func_177338_f() / 4)); state.format = format; }
        return state;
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
        if (records) { for (int base = 0; base + stride <= data.length; base += stride) { vertex = Arrays.copyOfRange(data, base, base + stride); keep(); } return; }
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
    /** nextVertexFormatElement: nothing to advance, the capture keeps one vertex at a time */
    public void func_181667_k() { }
    public int func_178989_h() { // getVertexCount
        return vertexCount;
    }
    /** getDrawMode */
    public int func_178979_i() { return drawMode; }
    /** isColorDisabled: only BufferBuilder.noColor() sets it, and nothing here honours that, so colours are always used */
    public boolean isColorDisabled() { return false; }
    boolean legacyBridgeTakes() { return LegacyWorldRender.active(); }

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
        @Override public void func_181668_a(int mode, VertexFormat format) { field_179010_r = true; super.drawMode = mode; super.format = format; }
        @Override public void func_178969_c(double x, double y, double z) { dx = x; dy = y; dz = z; }
        @Override public BufferBuilder func_181662_b(double x, double y, double z) { this.x = x + dx; this.y = y + dy; this.z = z + dz; return this; }
        @Override public BufferBuilder func_187315_a(double u, double v) { this.u = (float) u; this.v = (float) v; return this; }
        @Override public BufferBuilder func_181669_b(int r, int g, int b, int a) { argb = (a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | b & 255; return this; }
        @Override public BufferBuilder func_187314_a(int sky, int block) { return this; }
        @Override public void func_181675_d() { corners.add(new Corner((float) x, (float) y, (float) z, u, v, argb)); argb = -1; }
    }
    public static class State {
        private int[] data = new int[0];
        private VertexFormat format;
        public int[] func_179013_a() {
            return data;
        }
        public VertexFormat func_179016_d() {
            return format;
        }
        protected State() {}
    }
}
