package legacybridge.v1122.net.minecraft.client.model;

/** 1.12.2's box of a model part: 8 corners and 6 textured faces, its texture laid out from the offset (u, v). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelBox {
    private PositionTextureVertex[] field_78253_h; // vertexPositions
    public TexturedQuad[] field_78254_i; // quadList
    public float field_78252_a, field_78250_b, field_78251_c; // posX1, posY1, posZ1
    public float field_78248_d, field_78249_e, field_78246_f; // posX2, posY2, posZ2
    public String field_78247_g; // boxName

    public ModelBox(ModelRenderer r, int texU, int texV, float x, float y, float z, int dx, int dy, int dz, float delta) { this(r, texU, texV, x, y, z, dx, dy, dz, delta, r.field_78809_i); }
    public ModelBox(ModelRenderer r, int texU, int texV, float x, float y, float z, int dx, int dy, int dz, float delta, boolean mirror) {
        field_78252_a = x; field_78250_b = y; field_78251_c = z;
        field_78248_d = x + dx; field_78249_e = y + dy; field_78246_f = z + dz;
        field_78253_h = new PositionTextureVertex[8];
        field_78254_i = new TexturedQuad[6];
        float x2 = x + dx, y2 = y + dy, z2 = z + dz;
        x -= delta; y -= delta; z -= delta; x2 += delta; y2 += delta; z2 += delta;
        if (mirror) { float t = x2; x2 = x; x = t; }
        var v7 = new PositionTextureVertex(x, y, z, 0, 0); var v = new PositionTextureVertex(x2, y, z, 0, 8);
        var v1 = new PositionTextureVertex(x2, y2, z, 8, 8); var v2 = new PositionTextureVertex(x, y2, z, 8, 0);
        var v3 = new PositionTextureVertex(x, y, z2, 0, 0); var v4 = new PositionTextureVertex(x2, y, z2, 0, 8);
        var v5 = new PositionTextureVertex(x2, y2, z2, 8, 8); var v6 = new PositionTextureVertex(x, y2, z2, 8, 0);
        field_78253_h = new PositionTextureVertex[] {v7, v, v1, v2, v3, v4, v5, v6};
        float w = r.field_78801_a, h = r.field_78799_b;
        field_78254_i[0] = new TexturedQuad(new PositionTextureVertex[] {v4, v, v1, v5}, texU + dz + dx, texV + dz, texU + dz + dx + dz, texV + dz + dy, w, h);
        field_78254_i[1] = new TexturedQuad(new PositionTextureVertex[] {v7, v3, v6, v2}, texU, texV + dz, texU + dz, texV + dz + dy, w, h);
        field_78254_i[2] = new TexturedQuad(new PositionTextureVertex[] {v4, v3, v7, v}, texU + dz, texV, texU + dz + dx, texV + dz, w, h);
        field_78254_i[3] = new TexturedQuad(new PositionTextureVertex[] {v1, v2, v6, v5}, texU + dz + dx, texV + dz, texU + dz + dx + dx, texV, w, h);
        field_78254_i[4] = new TexturedQuad(new PositionTextureVertex[] {v, v7, v2, v1}, texU + dz, texV + dz, texU + dz + dx, texV + dz + dy, w, h);
        field_78254_i[5] = new TexturedQuad(new PositionTextureVertex[] {v3, v4, v5, v6}, texU + dz + dx + dz, texV + dz, texU + dz + dx + dz + dx, texV + dz + dy, w, h);
        if (mirror) for (TexturedQuad q : field_78254_i) q.func_78235_a();
    }
    /** render */
    public void func_178780_a(legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder buffer, float scale) { for (TexturedQuad q : field_78254_i) q.func_178765_a(buffer, scale); }
    /** setBoxName */
    public ModelBox func_78244_a(String name) { field_78247_g = name; return this; }
    protected ModelBox() {}
}
