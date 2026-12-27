package legacybridge.v1122.net.minecraft.client.model;

/** 1.12.2's model face: 4 vertices drawn as one quad with the face normal. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class TexturedQuad {
    public PositionTextureVertex[] field_78239_a; // vertexPositions
    public int field_78238_b; // nVertices
    private boolean field_78237_c; // invertNormal

    public TexturedQuad(PositionTextureVertex[] vertices) { field_78239_a = vertices; field_78238_b = vertices.length; }
    /** the quad with its texture rectangle (u1,v1)-(u2,v2) in pixels of a texW x texH texture */
    public TexturedQuad(PositionTextureVertex[] vertices, int u1, int v1, int u2, int v2, float texW, float texH) {
        this(vertices);
        vertices[0] = vertices[0].func_78240_a(u2 / texW, v1 / texH);
        vertices[1] = vertices[1].func_78240_a(u1 / texW, v1 / texH);
        vertices[2] = vertices[2].func_78240_a(u1 / texW, v2 / texH);
        vertices[3] = vertices[3].func_78240_a(u2 / texW, v2 / texH);
    }
    /** flipFace: reverse the vertex order (a mirrored box) */
    public void func_78235_a() {
        PositionTextureVertex[] r = new PositionTextureVertex[field_78239_a.length];
        for (int i = 0; i < field_78239_a.length; i++) r[i] = field_78239_a[field_78239_a.length - i - 1];
        field_78239_a = r;
    }
    /** draw: into the buffer (the caller's format is OLDMODEL_POSITION_TEX_NORMAL), then the Tessellator draws it */
    public void func_178765_a(legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder buffer, float scale) {
        var p = field_78239_a;
        double ax = p[1].field_78243_a.field_72450_a - p[0].field_78243_a.field_72450_a, ay = p[1].field_78243_a.field_72448_b - p[0].field_78243_a.field_72448_b, az = p[1].field_78243_a.field_72449_c - p[0].field_78243_a.field_72449_c;
        double bx = p[1].field_78243_a.field_72450_a - p[2].field_78243_a.field_72450_a, by = p[1].field_78243_a.field_72448_b - p[2].field_78243_a.field_72448_b, bz = p[1].field_78243_a.field_72449_c - p[2].field_78243_a.field_72449_c;
        double nx = by * az - bz * ay, ny = bz * ax - bx * az, nz = bx * ay - by * ax; // (v1 - v2) x (v1 - v0), as 1.12.2
        double len = Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len > 0) { nx /= len; ny /= len; nz /= len; }
        if (field_78237_c) { nx = -nx; ny = -ny; nz = -nz; }
        buffer.func_181668_a(7, legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats.field_181703_c);
        for (int i = 0; i < 4; i++) {
            var v = p[i];
            buffer.func_181662_b(v.field_78243_a.field_72450_a * scale, v.field_78243_a.field_72448_b * scale, v.field_78243_a.field_72449_c * scale)
                    .func_187315_a(v.field_78241_b, v.field_78242_c).func_181663_c((float) nx, (float) ny, (float) nz);
            buffer.func_181675_d();
        }
        legacybridge.v1122.net.minecraft.client.renderer.Tessellator.func_178181_a().func_78381_a();
    }
    protected TexturedQuad() {}
}
