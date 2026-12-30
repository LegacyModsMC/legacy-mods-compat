// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer.block.model;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BakedQuad implements legacybridge.v1122.net.minecraftforge.client.model.pipeline.IVertexProducer {
    protected legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format; private boolean diffuse; private int[] vertexData; private int tintIndex; private legacybridge.v1122.net.minecraft.util.EnumFacing face; private legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite sprite;
    public BakedQuad(int[] p0, int p1, legacybridge.v1122.net.minecraft.util.EnumFacing p2, legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite p3, boolean p4, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat p5) {
        vertexData = p0; tintIndex = p1; face = p2; sprite = p3; diffuse = p4; format = p5 != null ? p5 : legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats.field_176599_b; // ITEM: what vanilla's own quads are
    }
    /** getSprite */
    public legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite func_187508_a() { return sprite; }
    /** getVertexData */
    public int[] func_178209_a() { return vertexData; }
    /** getTintIndex */
    public int func_178211_c() { return tintIndex; }
    /** getFace */
    public legacybridge.v1122.net.minecraft.util.EnumFacing func_178210_d() { return face; }
    /** pipe: the quad's four vertices, element by element, as floats (position, colour 0..1 RGBA, uv, normal -1..1; padding as zeros) */
    public void pipe(legacybridge.v1122.net.minecraftforge.client.model.pipeline.IVertexConsumer p0) {
        p0.setTexture(sprite); p0.setQuadTint(tintIndex); p0.setQuadOrientation(face); p0.setApplyDiffuseLighting(diffuse);
        var f = p0.getVertexFormat();
        int stride = f.func_181719_f();
        for (int v = 0; v < 4; v++)
            for (int e = 0; e < f.func_177345_h(); e++) {
                int w = vertexData[v * stride + f.func_181720_d(e) / 4];
                var el = f.func_177348_c(e);
                float[] out = new float[el.func_177370_d()];
                switch (el.func_177375_c()) {
                    case POSITION, UV -> { for (int i = 0; i < out.length; i++) out[i] = Float.intBitsToFloat(vertexData[v * stride + f.func_181720_d(e) / 4 + i]); }
                    case COLOR -> { for (int i = 0; i < out.length; i++) out[i] = (w >> 8 * i & 0xFF) / 255F; }
                    case NORMAL -> { for (int i = 0; i < out.length; i++) out[i] = (byte) (w >> 8 * i) / 127F; }
                    default -> { }
                }
                p0.put(e, out);
            }
    }
    /** getFormat */
    public legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat getFormat() { return format; }
    /** shouldApplyDiffuseLighting */
    public boolean shouldApplyDiffuseLighting() { return diffuse; }
    protected BakedQuad() {}
    // ---- added by tools/stubgen --merge
    /** hasTintIndex */
    public boolean func_178212_b() { return tintIndex != -1; }
}
