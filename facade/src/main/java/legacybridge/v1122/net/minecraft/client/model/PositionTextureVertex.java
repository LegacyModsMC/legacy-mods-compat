package legacybridge.v1122.net.minecraft.client.model;

/** 1.12.2's model vertex: a position and its texture coordinates (0..1). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PositionTextureVertex {
    public legacybridge.v1122.net.minecraft.util.math.Vec3d field_78243_a; // vector3D
    public float field_78241_b; // texturePositionX
    public float field_78242_c; // texturePositionY
    public PositionTextureVertex(float x, float y, float z, float u, float v) { this(new legacybridge.v1122.net.minecraft.util.math.Vec3d(x, y, z), u, v); }
    public PositionTextureVertex(PositionTextureVertex other, float u, float v) { field_78243_a = other.field_78243_a; field_78241_b = u; field_78242_c = v; }
    public PositionTextureVertex(legacybridge.v1122.net.minecraft.util.math.Vec3d position, float u, float v) { field_78243_a = position; field_78241_b = u; field_78242_c = v; }
    /** setTexturePosition: a copy at new texture coordinates */
    public PositionTextureVertex func_78240_a(float u, float v) { return new PositionTextureVertex(this, u, v); }
    protected PositionTextureVertex() {}
}
