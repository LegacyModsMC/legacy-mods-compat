// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer.texture;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class TextureAtlasSprite {
    /** getMinU */
    public float func_94209_e() { return uv()[0]; }
    /** getMaxU */
    public float func_94212_f() { return uv()[1]; }
    /** getMinV */
    public float func_94206_g() { return uv()[2]; }
    /** getMaxV */
    public float func_94210_h() { return uv()[3]; }
    protected java.lang.String field_110984_i; // iconName
    /** getIconName */
    public java.lang.String func_94215_i() { return field_110984_i; }
    protected TextureAtlasSprite() {}
    // ---- added by tools/stubgen --merge
    public int field_130223_c;
    public int field_130224_d;
    /** Bumped by the backend whenever the modern atlas was stitched again: sprites then ask for their place anew. */
    public static volatile int legacyBridgeAtlasGeneration;
    private float[] uv; private int uvGeneration = -1;
    /** minU, maxU, minV, maxV, width, height: this sprite's place in the modern block atlas (D20), the whole texture when there is none yet. */
    private float[] uv() {
        float[] a = uv;
        if (a == null || uvGeneration != legacyBridgeAtlasGeneration) {
            uvGeneration = legacyBridgeAtlasGeneration;
            a = legacybridge.facade.backend.Backend.Holder.get().spriteUv(field_110984_i);
            uv = a = a != null ? a : new float[] {0, 1, 0, 1, 16, 16};
        }
        return a;
    }
    /** A named sprite (D20): its UVs are its place in the modern block atlas. */
    protected TextureAtlasSprite(java.lang.String p0) { field_110984_i = p0; }
    /** makeAtlasSprite */
    protected static legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite func_176604_a(legacybridge.v1122.net.minecraft.util.ResourceLocation p0) { return new TextureAtlasSprite(p0.toString()); }
    /** copyFrom: the size (the pixels come with the frames) */
    public void func_94217_a(legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite p0) { field_130223_c = p0.field_130223_c; field_130224_d = p0.field_130224_d; }
    /** getOriginX, getOriginY: its place in the atlas, in pixels */
    public int func_130010_a() { return origin(0); }
    public int func_110967_i() { return origin(2); }
    private int origin(int at) {
        float[] a = legacybridge.facade.backend.Backend.Holder.get().spriteUv(field_110984_i); // u0 u1 v0 v1 width height
        return a == null ? 0 : Math.round(a[at] * a[4 + at / 2] / (a[at + 1] - a[at]));
    }
    /** getIconWidth */
    public int func_94211_a() { return (int) uv()[4]; }
    /** getIconHeight */
    public int func_94216_b() { return (int) uv()[5]; }
    /** getInterpolatedU: 0..16 across the sprite */
    public float func_94214_a(double p0) { float[] a = uv(); return a[0] + (a[1] - a[0]) * (float) p0 / 16F; }
    /** getInterpolatedV */
    public float func_94207_b(double p0) { float[] a = uv(); return a[2] + (a[3] - a[2]) * (float) p0 / 16F; }
    public void func_94219_l() {
        legacybridge.facade.Stub.hit("TextureAtlasSprite.func_94219_l()V");
    }
    /** getFrameTextureData: that frame's mip levels (level 0 only) */
    public int[][] func_147965_a(int p0) { legacyBridgeLoadPng(); return (int[][]) field_110976_a.get(p0); }
    /** getFrameCount: a named sprite reads its png from the mods' assets on first ask (Tinkers' tinted sprites copy their base sprite's pixels) */
    public int func_110970_k() { legacyBridgeLoadPng(); return field_110976_a.size(); }
    private boolean pngTried;
    private void legacyBridgeLoadPng() {
        if (pngTried || !field_110976_a.isEmpty() || field_110984_i == null || field_110984_i.indexOf(':') < 0) return;
        pngTried = true;
        String ns = field_110984_i.substring(0, field_110984_i.indexOf(':')), path = field_110984_i.substring(field_110984_i.indexOf(':') + 1);
        try (var in = legacybridge.facade.backend.Backend.Holder.get().clientResource(ns, "textures/" + path + ".png")) {
            var img = in == null ? null : javax.imageio.ImageIO.read(in);
            if (img == null) return;
            int w = img.getWidth(), h = Math.min(w, img.getHeight()); // frames are square, stacked down the file
            if (field_130223_c <= 0) { field_130223_c = w; field_130224_d = h; }
            for (int y = 0; y + h <= img.getHeight(); y += h) field_110976_a.add(new int[][] {img.getRGB(0, y, w, h, null, 0, w)});
        } catch (java.io.IOException | RuntimeException e) { /* no png: no frames */ }
    }
    /** loadSprite: the size from the png; an animated sprite's frames are square, stacked down the file. */
    public void func_188538_a(legacybridge.v1122.net.minecraft.client.renderer.texture.PngSizeInfo p0, boolean p1) {
        field_130223_c = p0.field_188533_a;
        field_130224_d = p1 ? p0.field_188533_a : p0.field_188534_b;
    }
    /** loadSpriteFrames: each frame's pixels (ARGB), mip level 0 only (mods read level 0; the modern atlas makes its own mips). */
    public void func_188539_a(legacybridge.v1122.net.minecraft.client.resources.IResource p0, int p1) throws java.io.IOException {
        java.awt.image.BufferedImage img;
        try (var in = p0.func_110527_b()) { img = javax.imageio.ImageIO.read(in); }
        if (img == null) throw new java.io.IOException("not a png: " + p0);
        int w = img.getWidth(), h = field_130224_d > 0 && field_130224_d <= img.getHeight() ? field_130224_d : img.getHeight();
        if (field_130223_c <= 0) { field_130223_c = w; field_130224_d = h; }
        field_110976_a.clear();
        for (int y = 0; y + h <= img.getHeight(); y += h) {
            int[][] mips = new int[Math.max(1, p1)][];
            mips[0] = img.getRGB(0, y, w, h, null, 0, w);
            field_110976_a.add(mips);
        }
    }
    public void func_147963_d(int p0) { } // generateMipmaps: the modern atlas makes its own
    public boolean func_130098_m() {
        legacybridge.facade.Stub.hit("TextureAtlasSprite.func_130098_m()Z");
        return false;
    }
    /** setFramesTextureData */
    public void func_110968_a(java.util.List p0) { field_110976_a = p0; }
    public java.lang.String toString() {
        legacybridge.facade.Stub.hit("TextureAtlasSprite.toString()Ljava/lang/String;");
        return null;
    }
    /** Forge: whether load() makes this sprite's pixels (the backend then stitches them, D20); plain sprites come from their png */
    public boolean hasCustomLoader(legacybridge.v1122.net.minecraft.client.resources.IResourceManager p0, legacybridge.v1122.net.minecraft.util.ResourceLocation p1) { return false; }
    /** Forge custom loader: fill framesTextureData and width/height; true means it failed */
    public boolean load(legacybridge.v1122.net.minecraft.client.resources.IResourceManager p0, legacybridge.v1122.net.minecraft.util.ResourceLocation p1, java.util.function.Function p2) { return true; }
    // ---- added by tools/stubgen --merge
    public java.util.List field_110976_a = new java.util.ArrayList(); // framesTextureData: per frame, the mip levels' ARGB pixels
    public int field_110973_g;
    public int field_110983_h;
    public java.util.Collection getDependencies() {
        legacybridge.facade.Stub.hit("TextureAtlasSprite.getDependencies()Ljava/util/Collection;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    public int field_110975_c;
    public int field_110974_d;
    public void func_110971_a(int p0, int p1, int p2, int p3, boolean p4) {
        legacybridge.facade.Stub.hit("TextureAtlasSprite.func_110971_a(IIIIZ)V");
    }
    public float func_188537_a(float p0) {
        legacybridge.facade.Stub.hit("TextureAtlasSprite.func_188537_a(F)F");
        return 0F;
    }
    public float func_188536_b(float p0) {
        legacybridge.facade.Stub.hit("TextureAtlasSprite.func_188536_b(F)F");
        return 0F;
    }
    public void func_130102_n() {
        legacybridge.facade.Stub.hit("TextureAtlasSprite.func_130102_n()V");
    }
    // ---- added by tools/stubgen --merge
    public void func_110966_b(int p0) {
        legacybridge.facade.Stub.hit("TextureAtlasSprite.func_110966_b(I)V");
    }
    public void func_110969_c(int p0) {
        legacybridge.facade.Stub.hit("TextureAtlasSprite.func_110969_c(I)V");
    }
    /** clearFramesTextureData */
    public void func_130103_l() { field_110976_a = new java.util.ArrayList(); }
}
