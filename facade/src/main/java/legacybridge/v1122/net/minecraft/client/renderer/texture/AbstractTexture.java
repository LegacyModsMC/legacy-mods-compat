// Started as a GENERATED STUB (tools/stubgen); a texture's GL id is one of LegacyRender's (D17).
package legacybridge.v1122.net.minecraft.client.renderer.texture;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class AbstractTexture implements legacybridge.v1122.net.minecraft.client.renderer.texture.ITextureObject {
    protected int field_110553_a = -1; // glTextureId
    public AbstractTexture() {}
    public int func_110552_b() {
        if (field_110553_a == -1) field_110553_a = legacybridge.facade.client.LegacyRender.genTexture();
        return field_110553_a;
    }
    public void func_147631_c() {
        if (field_110553_a != -1) legacybridge.facade.client.LegacyRender.deleteGl(field_110553_a);
        field_110553_a = -1;
    }
    // ---- added by tools/stubgen --merge
    public boolean field_174938_d;
    public boolean field_174939_e;
}
