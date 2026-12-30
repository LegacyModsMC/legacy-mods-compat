// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer.texture;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class TextureUtil {
    /** readBufferedImage: the PNG as an image, the stream closed (1.12.2; IC2 reads its fluid cell mask) */
    public static java.awt.image.BufferedImage func_177053_a(java.io.InputStream in) throws java.io.IOException {
        try (in) { return javax.imageio.ImageIO.read(in); }
    }
    public static void func_147953_a(int[] p0, int p1, int p2) {
        legacybridge.facade.Stub.hit("TextureUtil.func_147953_a([III)V");
    }
    public TextureUtil() {}
    // ---- added by tools/stubgen --merge
    /** While non-null: the next upload lands in [0] instead of the texture (a sprite that only ever paints itself into the atlas, before there is one). */
    public static int[][][] legacyBridgeCatch;
    /** uploadTextureMipmap: a part of the bound texture, level by level. shortcut: the block atlas only (mods repaint their own sprites there) */
    public static void func_147955_a(int[][] p0, int p1, int p2, int p3, int p4, boolean p5, boolean p6) {
        if (legacyBridgeCatch != null) { legacyBridgeCatch[0] = p0; return; }
        if (legacybridge.facade.client.LegacyRender.texture.equals(TextureMap.field_110575_b.toString())) legacybridge.facade.backend.Backend.Holder.get().paintAtlas(p0, p1, p2, p3, p4);
    }
    public static int func_177054_c(int p0) {
        legacybridge.facade.Stub.hit("TextureUtil.func_177054_c(I)I");
        return 0;
    }
    // ---- added by tools/stubgen --merge
    /** readImageData: the texture's ARGB pixels, row by row (1.12.2; IC2's MaskOverlayModel) */
    // shortcut: reads the game's client resources directly, ignoring the passed manager's resource packs; upgrade if a mod passes its own manager
    public static int[] func_110986_a(legacybridge.v1122.net.minecraft.client.resources.IResourceManager p0, legacybridge.v1122.net.minecraft.util.ResourceLocation p1) throws java.io.IOException {
        java.io.InputStream in = legacybridge.facade.backend.Backend.Holder.get().clientResource(p1.func_110624_b(), p1.func_110623_a());
        if (in == null) throw new java.io.FileNotFoundException(p1.toString());
        java.awt.image.BufferedImage img = func_177053_a(in);
        if (img == null) throw new java.io.IOException("not an image: " + p1);
        int w = img.getWidth(), h = img.getHeight();
        return img.getRGB(0, 0, w, h, new int[w * h], 0, w);
    }
    // ---- added by tools/stubgen --merge
    /** glGenTextures */
    public static int func_110996_a() { return legacybridge.facade.client.LegacyRender.genTexture(); }
    /** deleteTexture */
    public static void func_147942_a(int p0) { legacybridge.facade.client.LegacyRender.deleteGl(p0); }
    /** uploadTextureImage */
    public static int func_110987_a(int p0, java.awt.image.BufferedImage p1) { int w = p1.getWidth(), h = p1.getHeight(); func_110988_a(p0, p1.getRGB(0, 0, w, h, null, 0, w), w, h); return p0; }
    /** generateMipmapData: each level half the size of the last, its pixels the mean of four (by how opaque they are) */
    public static int[][] func_147949_a(int p0, int p1, int[][] p2) {
        int[][] out = new int[p0 + 1][];
        out[0] = p2[0];
        for (int l = 1; l <= p0; l++) {
            if (l < p2.length && p2[l] != null) { out[l] = p2[l]; continue; }
            int[] from = out[l - 1];
            int w = p1 >> l - 1, half = w >> 1, h = w == 0 ? 0 : from.length / w >> 1;
            out[l] = new int[half * h];
            for (int y = 0; y < h; y++) for (int x = 0; x < half; x++) {
                int a = 0, r = 0, g = 0, b = 0;
                for (int k = 0; k < 4; k++) { int c = from[(2 * y + (k >> 1)) * w + 2 * x + (k & 1)], o = c >>> 24; a += o; r += (c >> 16 & 255) * o; g += (c >> 8 & 255) * o; b += (c & 255) * o; }
                out[l][y * half + x] = a == 0 ? 0 : a / 4 << 24 | r / a << 16 | g / a << 8 | b / a;
            }
        }
        return out;
    }
    // ---- added by tools/stubgen --merge
    /** uploadTexture: the pixels (ARGB) become that texture */
    public static void func_110988_a(int p0, int[] p1, int p2, int p3) { legacybridge.facade.client.LegacyRender.bindGl(p0); legacybridge.facade.client.LegacyRender.upload(p2, p3, p1); }
    /** allocateTexture: empty until its pixels come */
    public static void func_110991_a(int p0, int p1, int p2) { legacybridge.facade.client.LegacyRender.bindGl(p0); legacybridge.facade.client.LegacyRender.upload(p1, p2, new int[p1 * p2]); }
}
