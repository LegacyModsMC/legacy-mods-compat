// Started as a GENERATED STUB (tools/stubgen); now 1.12.2's value class.
package legacybridge.v1122.net.minecraft.util.math;

/** What a ray hit: a block (its position and face), an entity, or nothing. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RayTraceResult {
    private legacybridge.v1122.net.minecraft.util.math.BlockPos field_178783_e; // blockPos
    public legacybridge.v1122.net.minecraft.util.math.RayTraceResult.Type field_72313_a; // typeOfHit
    public legacybridge.v1122.net.minecraft.util.EnumFacing field_178784_b;            // sideHit
    public legacybridge.v1122.net.minecraft.util.math.Vec3d field_72307_f;             // hitVec
    public legacybridge.v1122.net.minecraft.entity.Entity field_72308_g;               // entityHit
    public RayTraceResult(legacybridge.v1122.net.minecraft.util.math.Vec3d hit, legacybridge.v1122.net.minecraft.util.EnumFacing side, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        this(Type.BLOCK, hit, side, pos);
    }
    public RayTraceResult(legacybridge.v1122.net.minecraft.util.math.Vec3d hit, legacybridge.v1122.net.minecraft.util.EnumFacing side) {
        this(Type.BLOCK, hit, side, legacybridge.v1122.net.minecraft.util.math.BlockPos.field_177992_a);
    }
    public RayTraceResult(legacybridge.v1122.net.minecraft.entity.Entity e) {
        this(e, new legacybridge.v1122.net.minecraft.util.math.Vec3d(e.field_70165_t, e.field_70163_u, e.field_70161_v));
    }
    public RayTraceResult(legacybridge.v1122.net.minecraft.entity.Entity e, legacybridge.v1122.net.minecraft.util.math.Vec3d hit) {
        field_72313_a = Type.ENTITY;
        field_72308_g = e;
        field_72307_f = hit;
    }
    public RayTraceResult(legacybridge.v1122.net.minecraft.util.math.RayTraceResult.Type type, legacybridge.v1122.net.minecraft.util.math.Vec3d hit, legacybridge.v1122.net.minecraft.util.EnumFacing side, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        field_72313_a = type;
        field_178783_e = pos;
        field_178784_b = side;
        field_72307_f = new legacybridge.v1122.net.minecraft.util.math.Vec3d(hit.field_72450_a, hit.field_72448_b, hit.field_72449_c);
    }
    /** getBlockPos */
    public legacybridge.v1122.net.minecraft.util.math.BlockPos func_178782_a() { return field_178783_e; }
    protected RayTraceResult() {}
    @Override public String toString() { return "HitResult{type=" + field_72313_a + ", blockpos=" + field_178783_e + ", f=" + field_178784_b + ", pos=" + field_72307_f + ", entity=" + field_72308_g + '}'; }

    public enum Type {
        MISS, BLOCK, ENTITY;
    }
    // ---- added by tools/stubgen --merge
    public int subHit;
    // ---- added by tools/stubgen --merge
    public java.lang.Object hitInfo;
}
