package legacybridge.facade.client;

/**
 * 1.12.2's fixed-function drawing, for legacy code drawing in the world (D20 TESRs): the matrix stack
 * (GlStateManager / GL11 push, translate, rotate, scale), the bound texture, the colour and the lightmap
 * coordinates. Quads legacy code draws (ModelRenderer boxes, the Tessellator) are captured transformed;
 * the backend draws them. Only active between {@link #begin} and {@link #end}; otherwise the 2D GUI path applies.
 */
public final class LegacyWorldRender {
    private LegacyWorldRender() {}

    /** One captured quad: 4 world-relative positions, 4 uv pairs (0..1 of the texture), its normal, colour (argbs: one per corner, null if all the same), light (-1: the block's) and the GL switches then. */
    public record Quad(String texture, float[] xyz, float[] uv, float nx, float ny, float nz, int argb, int[] argbs, int light, boolean blend, boolean additive, boolean unlit, boolean through) {
        /** The colour of a corner. */
        public int argb(int v) { return argbs == null ? argb : argbs[v]; }
    }

    private static boolean active;
    private static final java.util.ArrayDeque<float[]> STACK = new java.util.ArrayDeque<>();
    private static float[] m = identity();
    private static final int MODELVIEW = 0x1700, TEXTURE = 0x1702;
    private static int mode = MODELVIEW;
    private static final java.util.ArrayDeque<float[]> TEX_STACK = new java.util.ArrayDeque<>();
    private static float[] tex; // the texture matrix; null: identity
    private static java.util.List<Quad> out = new java.util.ArrayList<>();
    private static int light = -1;
    /** An item legacy code drew in the world (RenderItem.renderItem): its legacy stack, 1.12.2 transform name and the matrix then (row-major). */
    public record Item(Object stack, String transform, float[] matrix, int light) {}
    private static java.util.List<Item> items = new java.util.ArrayList<>();

    public static boolean active() { return active; }

    // block places legacy code asks the game to outline or crack this frame (Tinkers' hammer), the game draws them its own way
    private static java.util.List<int[]> outlines = new java.util.ArrayList<>(), cracks = new java.util.ArrayList<>();
    public static void outline(int x, int y, int z) { if (active) outlines.add(new int[] {x, y, z}); }
    public static void crack(int x, int y, int z) { if (active) cracks.add(new int[] {x, y, z}); }
    public static java.util.List<int[]> outlines() { return outlines; }
    public static java.util.List<int[]> cracks() { return cracks; }

    /** Start capturing (render thread); the matrix starts at the block's corner. */
    public static void begin() {
        LegacyRender.resetState(); // blend is off unless the renderer asks, as 1.12.2 draws entities
        active = true;
        STACK.clear();
        m = identity();
        mode = MODELVIEW;
        TEX_STACK.clear();
        tex = null;
        out = new java.util.ArrayList<>();
        items = new java.util.ArrayList<>();
        outlines = new java.util.ArrayList<>();
        cracks = new java.util.ArrayList<>();
        blocks = new java.util.ArrayList<>();
        texts = new java.util.ArrayList<>();
        light = -1;
        LegacyRender.r = LegacyRender.g = LegacyRender.b = LegacyRender.a = 1;
        bufVerts.clear();
        translation[0] = translation[1] = translation[2] = 0;
    }

    /** A string legacy code drew in the world: where, the matrix then (row-major), and whether it shows through walls. */
    public record Text(String s, float x, float y, int argb, boolean shadow, float[] matrix, boolean through) {}
    private static java.util.List<Text> texts = new java.util.ArrayList<>();
    /** The strings drawn since begin (call after end). */
    public static java.util.List<Text> texts() { var t = texts; texts = new java.util.ArrayList<>(); return t; }
    public static void text(String s, float x, float y, int argb, boolean shadow) { if (active) texts.add(new Text(s, x, y, argb, shadow, m.clone(), LegacyRender.through)); }

    /** How many quads so far. */
    public static int count() { return out.size(); }

    /** Stop capturing; the quads drawn since begin. */
    public static java.util.List<Quad> end() {
        active = false;
        STACK.clear();
        var q = out;
        out = new java.util.ArrayList<>();
        return q;
    }

    // ---- matrix (column vectors, row-major array: m[row * 4 + col])

    static float[] identity() { return new float[] {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1}; }

    /** glMatrixMode: which matrix push, pop, translate, rotate, scale and loadIdentity work on (begin starts in modelview). */
    public static void matrixMode(int glMode) { if (active) mode = glMode; }
    /** glLoadIdentity. shortcut: only the texture matrix; a modelview reset would mean "the camera", add when a world renderer does that */
    public static void loadIdentity() { if (active && mode == TEXTURE) tex = null; }

    private static void mul(float[] b) {
        if (mode == MODELVIEW) m = mul(m, b);
        else if (mode == TEXTURE) tex = mul(tex == null ? identity() : tex, b);
        // projection: the modern renderer's business
    }

    private static float[] mul(float[] a, float[] b) {
        float[] r = new float[16];
        for (int i = 0; i < 4; i++)
            for (int j = 0; j < 4; j++)
                r[i * 4 + j] = a[i * 4] * b[j] + a[i * 4 + 1] * b[4 + j] + a[i * 4 + 2] * b[8 + j] + a[i * 4 + 3] * b[12 + j];
        return r;
    }

    public static void push() {
        if (mode == MODELVIEW) STACK.push(m.clone());
        else if (mode == TEXTURE) TEX_STACK.push(tex == null ? identity() : tex.clone());
    }
    public static void pop() {
        if (mode == MODELVIEW) { if (!STACK.isEmpty()) m = STACK.pop(); }
        else if (mode == TEXTURE && !TEX_STACK.isEmpty()) tex = TEX_STACK.pop();
    }
    public static void translate(double x, double y, double z) { mul(new float[] {1, 0, 0, (float) x, 0, 1, 0, (float) y, 0, 0, 1, (float) z, 0, 0, 0, 1}); }
    public static void scale(double x, double y, double z) { mul(new float[] {(float) x, 0, 0, 0, 0, (float) y, 0, 0, 0, 0, (float) z, 0, 0, 0, 0, 1}); }

    /** glMultMatrix: OpenGL keeps a matrix column by column. */
    public static void multiply(java.nio.DoubleBuffer b) {
        float[] r = new float[16];
        for (int i = 0; i < 16; i++) r[i % 4 * 4 + i / 4] = (float) b.get(b.position() + i);
        mul(r);
    }

    /** glRotate: degrees about the axis (normalised), right-handed as OpenGL. */
    public static void rotate(double degrees, double x, double y, double z) {
        double len = Math.sqrt(x * x + y * y + z * z);
        if (len == 0) return;
        x /= len; y /= len; z /= len;
        double a = Math.toRadians(degrees), c = Math.cos(a), s = Math.sin(a), t = 1 - c;
        mul(new float[] {
                (float) (t * x * x + c), (float) (t * x * y - s * z), (float) (t * x * z + s * y), 0,
                (float) (t * x * y + s * z), (float) (t * y * y + c), (float) (t * y * z - s * x), 0,
                (float) (t * x * z - s * y), (float) (t * y * z + s * x), (float) (t * z * z + c), 0,
                0, 0, 0, 1});
    }

    /** OpenGlHelper.setLightmapTextureCoords: the packed light later quads use (block light in u, sky light in v). */
    public static void lightmap(float u, float v) { light = ((int) v & 0xFFFF) << 16 | ((int) u & 0xFFFF); }

    /** The items drawn since begin (call after end). */
    public static java.util.List<Item> items() { var i = items; items = new java.util.ArrayList<>(); return i; }

    /** RenderItem.renderItem in the world: the backend draws the item's modern model at the current matrix. */
    public static void item(Object legacyStack, String transform) { if (active) items.add(new Item(legacyStack, transform, m.clone(), light)); }

    /** A block legacy code drew in the world (BlockRendererDispatcher.renderBlockBrightness): its legacy state and the matrix of its unit cube (row-major). */
    public record Block(Object state, float[] matrix, int light) {}
    private static java.util.List<Block> blocks = new java.util.ArrayList<>();
    public static java.util.List<Block> blocks() { var b = blocks; blocks = new java.util.ArrayList<>(); return b; }

    /** renderBlockBrightness in the world. Every call is kept: IC2's primed explosives draw the same block a second time as their white flash (the backend spots the repeat). */
    public static void block(Object legacyState, float brightness) {
        if (!active) return;
        push();
        translate(0, 0, -1); // 1.12.2 draws the cube at z -1..0
        blocks.add(new Block(legacyState, m.clone(), light));
        pop();
    }

    // ---- emitting

    /** A quad in the current model space: 4 positions, their uvs (0..1), drawn with the bound texture and colour. */
    public static void quad(float[] xyz, float[] uv) { quad(xyz, uv, LegacyRender.color()); }

    /** One colour, or one per corner. */
    static void quad(float[] xyz, float[] uv, int... colors) {
        if (!active) return;
        float[] w = new float[12];
        for (int v = 0; v < 4; v++) {
            float x = xyz[v * 3], y = xyz[v * 3 + 1], z = xyz[v * 3 + 2];
            w[v * 3] = m[0] * x + m[1] * y + m[2] * z + m[3];
            w[v * 3 + 1] = m[4] * x + m[5] * y + m[6] * z + m[7];
            w[v * 3 + 2] = m[8] * x + m[9] * y + m[10] * z + m[11];
        }
        // the face normal, from the transformed corners (1.12.2: (v1 - v2) x (v1 - v0))
        float ax = w[3] - w[6], ay = w[4] - w[7], az = w[5] - w[8], bx = w[3] - w[0], by = w[4] - w[1], bz = w[5] - w[2];
        float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
        float n = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (n > 0) { nx /= n; ny /= n; nz /= n; }
        boolean add = LegacyRender.blend && LegacyRender.additive;
        if (add) for (int i = 0; i < colors.length; i++) { // the game adds the colour as it is, so the fading goes into the colour
            int c = colors[i], a = c >>> 24;
            colors[i] = 0xFF000000 | ((c >> 16 & 255) * a / 255) << 16 | ((c >> 8 & 255) * a / 255) << 8 | (c & 255) * a / 255;
        }
        boolean same = java.util.Arrays.stream(colors).allMatch(c -> c == colors[0]);
        out.add(new Quad(LegacyRender.textureOff ? LegacyRender.white() : LegacyRender.texture, w, textured(uv), nx, ny, nz, colors[0], same ? null : colors, light, LegacyRender.blend, add, LegacyRender.unlit, LegacyRender.through));
    }

    /** The uvs through the texture matrix, moved by whole textures back to 0..1 (GL textures repeat: a flip gives v -1..0). */
    private static float[] textured(float[] uv) {
        float[] r = uv.clone();
        if (tex == null) return r;
        for (int c = 0; c < 2; c++) {
            float min = Float.MAX_VALUE;
            for (int v = 0; v < 4; v++) {
                r[v * 2 + c] = tex[c * 4] * uv[v * 2] + tex[c * 4 + 1] * uv[v * 2 + 1] + tex[c * 4 + 3];
                min = Math.min(min, r[v * 2 + c]);
            }
            float whole = (float) Math.floor(min + 1e-4); // the margin: rounding must not push an edge at 0 a texture further
            for (int v = 0; v < 4; v++) r[v * 2 + c] -= whole;
        }
        return r;
    }

    // ---- the Tessellator in world mode: BufferBuilder pos/tex/color/lightmap, setTranslation, draw

    private static final java.util.List<float[]> bufVerts = new java.util.ArrayList<>(); // x y z u v argb hasColor light
    private static float[] nextVert = newVert();
    private static int bufMode;
    private static final double[] translation = new double[3];

    private static float[] newVert() { return new float[] {0, 0, 0, 0, 0, 0, 0, -1}; }

    public static void bufBegin(int glMode) { bufVerts.clear(); bufMode = glMode; nextVert = newVert(); }
    public static void bufPos(double x, double y, double z) { nextVert[0] = (float) (x + translation[0]); nextVert[1] = (float) (y + translation[1]); nextVert[2] = (float) (z + translation[2]); }
    public static void bufTex(double u, double v) { nextVert[3] = (float) u; nextVert[4] = (float) v; }
    public static void bufColor(int r, int g, int b, int a) { nextVert[5] = Float.intBitsToFloat((a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | b & 255); nextVert[6] = 1; }
    public static void bufLight(int sky, int block) { nextVert[7] = Float.intBitsToFloat((sky & 0xFFFF) << 16 | (block & 0xFFFF)); }
    public static void bufEnd() { bufVerts.add(nextVert); nextVert = newVert(); }
    public static void setTranslation(double x, double y, double z) { translation[0] = x; translation[1] = y; translation[2] = z; }

    // ---- 1.12.2 vertex buffer objects (VertexBuffer): BufferBuilder.getByteBuffer hands over what was built, drawArrays replays it

    private static final java.util.Map<Integer, Object[]> BUILT = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.atomic.AtomicInteger BUILT_IDS = new java.util.concurrent.atomic.AtomicInteger();

    /** BufferBuilder.getByteBuffer: a token for the vertices built so far (their mode and a copy), taken once by VertexBuffer.bufferData. */
    public static java.nio.ByteBuffer bufSnapshot() {
        int id = BUILT_IDS.incrementAndGet();
        BUILT.put(id, new Object[] {bufMode, new java.util.ArrayList<>(bufVerts)});
        return java.nio.ByteBuffer.allocate(4).putInt(0, id);
    }

    /** VertexBuffer.bufferData: the vertices behind a token (mode, list), or null for an unknown one. */
    public static Object[] takeSnapshot(java.nio.ByteBuffer token) { return token == null || token.capacity() < 4 ? null : BUILT.remove(token.getInt(0)); }

    /** VertexBuffer.drawArrays: kept vertices drawn now, in the current transform (as a GL buffer draws in the current matrix). */
    @SuppressWarnings("unchecked")
    public static void drawSnapshot(Object[] snapshot) {
        if (!active || snapshot == null) return;
        var savedVerts = new java.util.ArrayList<>(bufVerts);
        int savedMode = bufMode;
        bufVerts.clear();
        bufVerts.addAll((java.util.List<float[]>) snapshot[1]);
        bufMode = (Integer) snapshot[0];
        bufDraw();
        bufVerts.addAll(savedVerts);
        bufMode = savedMode;
    }

    /**
     * Tessellator.draw: GL_QUADS (7) become quads; triangles (4), strips (5) and fans (6) become quads with a repeated last corner
     * (a degenerate quad draws as the triangle). shortcut: lines and points are dropped; add when a mod draws them in the world.
     */
    public static void bufDraw() {
        java.util.List<int[]> corners = new java.util.ArrayList<>();
        int n = bufVerts.size();
        switch (bufMode) {
            case 7 -> { for (int i = 0; i + 3 < n; i += 4) corners.add(new int[] {i, i + 1, i + 2, i + 3}); }
            case 4 -> { for (int i = 0; i + 2 < n; i += 3) corners.add(new int[] {i, i + 1, i + 2, i + 2}); }
            case 5 -> { for (int i = 0; i + 2 < n; i++) corners.add(i % 2 == 0 ? new int[] {i, i + 1, i + 2, i + 2} : new int[] {i + 1, i, i + 2, i + 2}); }
            case 6 -> { for (int i = 1; i + 1 < n; i++) corners.add(new int[] {0, i, i + 1, i + 1}); }
            default -> { }
        }
        for (int[] c : corners) {
            float[] xyz = new float[12], uv = new float[8];
            for (int k = 0; k < 4; k++) {
                float[] v = bufVerts.get(c[k]);
                xyz[k * 3] = v[0]; xyz[k * 3 + 1] = v[1]; xyz[k * 3 + 2] = v[2];
                uv[k * 2] = v[3]; uv[k * 2 + 1] = v[4];
            }
            float[] first = bufVerts.get(c[0]);
            int saved = light;
            if (first[7] != -1f) light = Float.floatToRawIntBits(first[7]);
            int[] colors = new int[4];
            for (int k = 0; k < 4; k++) { float[] v = bufVerts.get(c[k]); colors[k] = v[6] == 1 ? Float.floatToRawIntBits(v[5]) : LegacyRender.color(); }
            quad(xyz, uv, colors);
            light = saved;
        }
        bufVerts.clear();
    }
}
