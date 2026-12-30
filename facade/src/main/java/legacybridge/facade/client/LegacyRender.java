package legacybridge.facade.client;

import legacybridge.facade.backend.Backend;

/**
 * The 1.12.2 immediate-mode drawing state a legacy window uses (D17): the bound texture, the
 * GlStateManager colour and the Tessellator's vertices. Quads are drawn as axis-aligned rectangles
 * through the backend's GuiDraw, which is all GUIs need. Outside a legacy window's draw, nothing is drawn.
 */
public final class LegacyRender {
    private LegacyRender() {}

    public static String texture = "minecraft:textures/misc/unknown_pack.png";
    public static float r = 1, g = 1, b = 1, a = 1;
    /** glColorMask with red, green and blue off: a GUI's depth-only rectangle (OpenBlocks' projector) is not painted. */
    public static boolean colorOff;

    public static Backend.GuiDraw draw() {
        try { return Backend.Holder.get().guiDraw(); } catch (IllegalStateException e) { return null; }
    }

    // ---- raw GL textures (1.12.2 mods that upload their own pixels: IC2's GlTexture): each generated id becomes a modern
    // dynamic texture named legacybridge:dynamic/gl_<id> when its pixels arrive; binding the id draws with it
    private static final java.util.concurrent.atomic.AtomicInteger NEXT_GL = new java.util.concurrent.atomic.AtomicInteger(1 << 20);
    private static final java.util.Map<Integer, String> GL_TEXTURES = new java.util.concurrent.ConcurrentHashMap<>();
    private static int boundGl;

    public static int genTexture() { return NEXT_GL.getAndIncrement(); }

    /** A GL id that draws with a resource texture ("ic2:textures/gui/x.png"): a SimpleTexture's id, which mods bind by number. */
    public static int idFor(legacybridge.v1122.net.minecraft.util.ResourceLocation rl) {
        int id = genTexture();
        GL_TEXTURES.put(id, rl.func_110624_b() + ":" + rl.func_110623_a().toLowerCase(java.util.Locale.ROOT));
        return id;
    }

    /** glBindTexture / GlStateManager.bindTexture: one of ours draws with its uploaded pixels; others keep the bound resource. */
    public static void bindGl(int id) {
        if (textureUnit != DEFAULT_UNIT) return;
        boundGl = id;
        String name = GL_TEXTURES.get(id);
        if (name != null) texture = name;
    }

    private static final java.util.Map<Integer, int[]> PIXELS = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Map<Integer, Integer> WIDTHS = new java.util.concurrent.ConcurrentHashMap<>();

    /** TextureUtil.allocateTexture: an empty (clear) texture of this id, filled by updateRegion. */
    public static void allocate(int id, int width, int height) {
        if (width <= 0 || height <= 0) return;
        WIDTHS.put(id, width);
        PIXELS.put(id, new int[width * height]);
    }

    /** glTexSubImage2D: a region of the bound, allocated texture (ARGB, row by row), then the whole texture goes up again. */
    public static void updateRegion(int x, int y, int width, int height, int[] argb) {
        int[] all = PIXELS.get(boundGl);
        if (all == null) return;
        int stride = WIDTHS.get(boundGl), rows = all.length / stride;
        if (x < 0 || y < 0 || x + width > stride || y + height > rows || argb.length < width * height) return;
        for (int row = 0; row < height; row++) System.arraycopy(argb, row * width, all, (y + row) * stride + x, width);
        upload(stride, rows, all);
    }

    /** glTexImage2D for the bound id: its pixels (ARGB, row by row) become a modern texture. */
    public static void upload(int width, int height, int[] argb) {
        if (boundGl < (1 << 20) || width <= 0 || height <= 0 || argb.length < width * height) return;
        String name = "legacybridge:dynamic/gl_" + boundGl;
        GL_TEXTURES.put(boundGl, name);
        Backend.Holder.get().uploadTexture(name, width, height, argb);
        texture = name;
    }

    public static void deleteGl(int id) {
        PIXELS.remove(id);
        WIDTHS.remove(id);
        String name = GL_TEXTURES.remove(id);
        if (name != null) Backend.Holder.get().releaseTexture(name);
    }

    public static void bind(legacybridge.v1122.net.minecraft.util.ResourceLocation rl) {
        texture = rl.func_110624_b() + ":" + rl.func_110623_a().toLowerCase(java.util.Locale.ROOT);
    }

    public static int color() { return argb(r, g, b, a); }

    public static int argb(float r, float g, float b, float a) {
        return channel(a) << 24 | channel(r) << 16 | channel(g) << 8 | channel(b);
    }
    private static int channel(float f) { return Math.clamp(Math.round(f * 255), 0, 255); } // GL clamps: glColor(1.2) is full, not dark

    /** 1.12.2 text colours often leave alpha 0, meaning opaque. */
    public static int textColor(int c) { return (c & 0xFC000000) == 0 ? c | 0xFF000000 : c; }

    public static void blit(double x0, double y0, double x1, double y1, double u0, double v0, double u1, double v1) {
        Backend.GuiDraw d = draw();
        if (d != null) d.blit(texture, x0, y0, x1, y1, u0, v0, u1, v1, color());
    }

    // ---- the Tessellator's buffer
    private static final java.util.List<double[]> VERTS = new java.util.ArrayList<>(); // x, y, u, v, hasTex, argb, hasColor
    private static double[] next = new double[7];
    private static int mode;

    /** glEnable(GL_BLEND): what is drawn now may be see-through. */
    public static boolean blend;
    /** glBlendFunc(..., GL_ONE): light added to what is behind (particles, glows). */
    public static boolean additive;
    public static boolean whiteBlendColor; // glBlendColor is white: GL_CONSTANT_COLOR then means GL_ONE
    /** GL_TEXTURE_2D off: plain colour. shortcut: world drawing only; a screen's quad with texture coordinates keeps its texture, add when a window relies on it */
    public static boolean textureOff;
    private static final int DEFAULT_UNIT = 0x84C0; // GL_TEXTURE0
    private static int textureUnit = DEFAULT_UNIT;
    /** setActiveTexture: mods switch to the light map's unit to turn that off; the switches then leave the picture alone. */
    public static void textureUnit(int unit) { textureUnit = unit; }
    /** enableTexture2D / disableTexture2D for the active unit */
    public static void texture2d(boolean on) { if (textureUnit == DEFAULT_UNIT) textureOff = !on; }
    /** GL_LIGHTING off: no shading by direction. */
    public static boolean unlit;
    /** GL_DEPTH_TEST off: seen through walls (name tags). */
    public static boolean through;
    /** GL_FOG off (a sky renderer's suns and stars). Only sky drawing fogs its quads. */
    public static boolean noFog;
    private static final java.util.ArrayDeque<boolean[]> ATTRIBS = new java.util.ArrayDeque<>();

    /** glEnable / glDisable of a capability that changes how quads look; the others are the modern renderer's business. */
    public static void capability(int cap, boolean on) {
        switch (cap) {
            case 0x0BE2 -> blend = on;
            case 0x0DE1 -> texture2d(on);
            case 0x0B50 -> unlit = !on;
            case 0x0B71 -> through = !on;
            case 0x0B60 -> noFog = !on;
            default -> { }
        }
    }
    public static boolean capability(int cap) {
        return switch (cap) { case 0x0BE2 -> blend; case 0x0DE1 -> !textureOff; case 0x0B50 -> !unlit; case 0x0B71 -> !through; case 0x0B60 -> !noFog; default -> false; };
    }
    /** glPushAttrib. shortcut: always these switches, whatever the mask; the colour isn't kept */
    public static void pushAttrib() { ATTRIBS.push(new boolean[] {blend, additive, textureOff, unlit, through, noFog}); }
    public static void popAttrib() { if (!ATTRIBS.isEmpty()) state(ATTRIBS.pop()); }
    /** Everything as 1.12.2 has it before an entity: nothing leaks from the last one. */
    static void resetState() { textureUnit = DEFAULT_UNIT; ATTRIBS.clear(); state(new boolean[6]); }
    private static void state(boolean[] s) { blend = s[0]; additive = s[1]; textureOff = s[2]; unlit = s[3]; through = s[4]; noFog = s[5]; }

    /** The texture of quads drawn with textures off: one white pixel. */
    public static final String WHITE = "legacybridge:dynamic/white";
    private static boolean whiteMade;
    static String white() {
        if (!whiteMade) try { Backend.Holder.get().uploadTexture(WHITE, 1, 1, new int[] {-1}); whiteMade = true; } catch (IllegalStateException e) { /* no game (tests) */ }
        return WHITE;
    }

    public static void begin(int glMode) { VERTS.clear(); mode = glMode; next = new double[7]; }
    public static void pos(double x, double y) { next[0] = x; next[1] = y; }
    public static void tex(double u, double v) { next[2] = u; next[3] = v; next[4] = 1; }
    public static void vertexColor(int r, int g, int b, int a) { next[5] = (a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | b & 255; next[6] = 1; }
    public static void endVertex() { VERTS.add(next); next = new double[7]; }

    // ---- immediate mode (glBegin ... glEnd): the current texture coordinate carries from vertex to vertex; a world drawing or a screen takes it
    private static double imU, imV;
    private static boolean imTex;
    public static void immediateBegin(int glMode) {
        imTex = false;
        if (LegacyWorldRender.active()) LegacyWorldRender.bufBegin(glMode); else begin(glMode);
    }
    public static void immediateTex(double u, double v) { imU = u; imV = v; imTex = true; }
    public static void immediateVertex(double x, double y, double z) {
        if (LegacyWorldRender.active()) { LegacyWorldRender.bufPos(x, y, z); if (imTex) LegacyWorldRender.bufTex(imU, imV); LegacyWorldRender.bufEnd(); }
        else { pos(x, y); if (imTex) tex(imU, imV); endVertex(); }
    }
    /** glEnd. shortcut: one colour per primitive run (the current colour at the end), per-vertex glColor is not kept; upgrade when a mod blends colours across a face. */
    public static void immediateEnd() { if (LegacyWorldRender.active()) LegacyWorldRender.bufDraw(); else flush(); }

    /** Draw the buffered quads (GL_QUADS = 7). shortcut: other primitive modes are dropped; add when a mod draws lines or triangles in a GUI. */
    public static void flush() {
        Backend.GuiDraw d = draw();
        if (d != null && mode == 7) {
            for (int i = 0; i + 3 < VERTS.size(); i += 4) {
                double[] lo = VERTS.get(i), hi = VERTS.get(i);
                for (int k = i; k < i + 4; k++) {
                    double[] v = VERTS.get(k);
                    if (v[0] + v[1] < lo[0] + lo[1]) lo = v;
                    if (v[0] + v[1] > hi[0] + hi[1]) hi = v;
                }
                int c = lo[6] == 1 ? (int) (long) lo[5] : color();
                if (lo[4] == 1) d.blit(texture, lo[0], lo[1], hi[0], hi[1], lo[2], lo[3], hi[2], hi[3], c);
                else d.fill(lo[0], lo[1], hi[0], hi[1], c);
            }
        }
        VERTS.clear();
    }
}
