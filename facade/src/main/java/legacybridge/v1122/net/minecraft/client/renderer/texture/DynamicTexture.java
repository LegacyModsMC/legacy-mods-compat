// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer.texture;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class DynamicTexture extends legacybridge.v1122.net.minecraft.client.renderer.texture.AbstractTexture {
    private int[] pixels; private int width, height; // ARGB
    public DynamicTexture(int p0, int p1) { width = p0; height = p1; pixels = new int[p0 * p1]; TextureUtil.func_110991_a(func_110552_b(), p0, p1); }
    /** updateDynamicTexture */
    public void func_110564_a() { TextureUtil.func_110988_a(func_110552_b(), pixels, width, height); }
    /** getTextureData */
    public int[] func_110565_c() { return pixels; }
    protected DynamicTexture() {}
}
