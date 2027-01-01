// Started as a GENERATED STUB (tools/stubgen); now 1.12.2's value class.
package legacybridge.v1122.net.minecraft.util.math;

import legacybridge.v1122.net.minecraft.entity.Entity;
import legacybridge.v1122.net.minecraft.util.EnumFacing;

/** What a ray hit: a block (its position and face), an entity, or nothing. */
public class RayTraceResult {
    private BlockPos field_178783_e; // blockPos
    public RayTraceResult.Type field_72313_a; // typeOfHit
    public EnumFacing field_178784_b;            // sideHit
    public Vec3d field_72307_f;             // hitVec
    public Entity field_72308_g;               // entityHit
    public RayTraceResult(Vec3d hit, EnumFacing side, BlockPos pos) {
        this(Type.BLOCK, hit, side, pos);
    }
    public RayTraceResult(Vec3d hit, EnumFacing side) {
        this(Type.BLOCK, hit, side, BlockPos.field_177992_a);
    }
    public RayTraceResult(Entity e) {
        this(e, new Vec3d(e.field_70165_t, e.field_70163_u, e.field_70161_v));
    }
    public RayTraceResult(Entity e, Vec3d hit) {
        field_72313_a = Type.ENTITY;
        field_72308_g = e;
        field_72307_f = hit;
    }
    public RayTraceResult(RayTraceResult.Type type, Vec3d hit, EnumFacing side, BlockPos pos) {
        field_72313_a = type;
        field_178783_e = pos;
        field_178784_b = side;
        field_72307_f = new Vec3d(hit.field_72450_a, hit.field_72448_b, hit.field_72449_c);
    }
    /** getBlockPos */
    public BlockPos func_178782_a() { return field_178783_e; }
    protected RayTraceResult() {}
    @Override public String toString() { return "HitResult{type=" + field_72313_a + ", blockpos=" + field_178783_e + ", f=" + field_178784_b + ", pos=" + field_72307_f + ", entity=" + field_72308_g + '}'; }

    public enum Type {
        MISS, BLOCK, ENTITY;
    }
    public int subHit;
    public Object hitInfo;
}
