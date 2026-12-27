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
    protected TextureUtil() {}
    // ---- added by tools/stubgen --merge
    public static void func_147955_a(int[][] p0, int p1, int p2, int p3, int p4, boolean p5, boolean p6) {
        legacybridge.facade.Stub.hit("TextureUtil.func_147955_a([[IIIIIZZ)V");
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
    public static int func_110996_a() {
        legacybridge.facade.Stub.hit("TextureUtil.func_110996_a()I");
        return 0;
    }
    public static void func_147942_a(int p0) {
        legacybridge.facade.Stub.hit("TextureUtil.func_147942_a(I)V");
    }
    public static int func_110987_a(int p0, java.awt.image.BufferedImage p1) {
        legacybridge.facade.Stub.hit("TextureUtil.func_110987_a(ILjava/awt/image/BufferedImage;)I");
        return 0;
    }
    public static int[][] func_147949_a(int p0, int p1, int[][] p2) {
        legacybridge.facade.Stub.hit("TextureUtil.func_147949_a(II[[I)[[I");
        return null;
    }
}
