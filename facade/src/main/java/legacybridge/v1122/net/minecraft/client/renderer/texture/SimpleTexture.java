// Started as a GENERATED STUB (tools/stubgen); a resource texture: binding its GL id draws with that resource (D17).
package legacybridge.v1122.net.minecraft.client.renderer.texture;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SimpleTexture extends legacybridge.v1122.net.minecraft.client.renderer.texture.AbstractTexture {
    protected legacybridge.v1122.net.minecraft.util.ResourceLocation field_110568_b; // textureLocation
    public SimpleTexture(legacybridge.v1122.net.minecraft.util.ResourceLocation p0) { field_110568_b = p0; }
    protected SimpleTexture() {}
    @Override public int func_110552_b() {
        if (field_110553_a == -1 && field_110568_b != null) field_110553_a = legacybridge.facade.client.LegacyRender.idFor(field_110568_b);
        return super.func_110552_b();
    }
}
