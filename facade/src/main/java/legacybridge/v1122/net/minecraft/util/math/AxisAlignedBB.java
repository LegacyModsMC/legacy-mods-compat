// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util.math;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class AxisAlignedBB {
    public final double field_72340_a; // minX
    public final double field_72338_b; // minY
    public final double field_72339_c; // minZ
    public final double field_72336_d; // maxX
    public final double field_72337_e; // maxY
    public final double field_72334_f; // maxZ
    // 1.12.2's own arithmetic throughout: a plain value class
    public AxisAlignedBB(double x1, double y1, double z1, double x2, double y2, double z2) {
        field_72340_a = Math.min(x1, x2); field_72338_b = Math.min(y1, y2); field_72339_c = Math.min(z1, z2);
        field_72336_d = Math.max(x1, x2); field_72337_e = Math.max(y1, y2); field_72334_f = Math.max(z1, z2);
    }
    public AxisAlignedBB(BlockPos pos) { this(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p(), pos.func_177958_n() + 1, pos.func_177956_o() + 1, pos.func_177952_p() + 1); }
    public AxisAlignedBB(BlockPos a, BlockPos b) { this(a.func_177958_n(), a.func_177956_o(), a.func_177952_p(), b.func_177958_n(), b.func_177956_o(), b.func_177952_p()); }
    public AxisAlignedBB(Vec3d a, Vec3d b) { this(a.field_72450_a, a.field_72448_b, a.field_72449_c, b.field_72450_a, b.field_72448_b, b.field_72449_c); }
    protected AxisAlignedBB() { this(0, 0, 0, 0, 0, 0); }
    /** expand (addCoord): stretched towards the given direction */
    public AxisAlignedBB func_72321_a(double x, double y, double z) {
        return new AxisAlignedBB(field_72340_a + Math.min(x, 0), field_72338_b + Math.min(y, 0), field_72339_c + Math.min(z, 0), field_72336_d + Math.max(x, 0), field_72337_e + Math.max(y, 0), field_72334_f + Math.max(z, 0));
    }
    /** grow: wider by the amounts on both sides */
    public AxisAlignedBB func_72314_b(double x, double y, double z) {
        return new AxisAlignedBB(field_72340_a - x, field_72338_b - y, field_72339_c - z, field_72336_d + x, field_72337_e + y, field_72334_f + z);
    }
    /** grow, the same on every side */
    public AxisAlignedBB func_186662_g(double v) { return func_72314_b(v, v, v); }
    /** offset */
    public AxisAlignedBB func_72317_d(double x, double y, double z) {
        return new AxisAlignedBB(field_72340_a + x, field_72338_b + y, field_72339_c + z, field_72336_d + x, field_72337_e + y, field_72334_f + z);
    }
    /** offset by a block position */
    public AxisAlignedBB func_186670_a(BlockPos pos) { return func_72317_d(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p()); }
    /** offset by a vector */
    public AxisAlignedBB func_191194_a(Vec3d v) { return func_72317_d(v.field_72450_a, v.field_72448_b, v.field_72449_c); }
    /** intersects */
    public boolean func_72326_a(AxisAlignedBB o) {
        return field_72340_a < o.field_72336_d && field_72336_d > o.field_72340_a && field_72338_b < o.field_72337_e && field_72337_e > o.field_72338_b && field_72339_c < o.field_72334_f && field_72334_f > o.field_72339_c;
    }
    /** contains (1.12.2: the faces don't count) */
    public boolean func_72318_a(Vec3d v) {
        return v.field_72450_a > field_72340_a && v.field_72450_a < field_72336_d && v.field_72448_b > field_72338_b && v.field_72448_b < field_72337_e && v.field_72449_c > field_72339_c && v.field_72449_c < field_72334_f;
    }
    /** union */
    public AxisAlignedBB func_111270_a(AxisAlignedBB o) {
        return new AxisAlignedBB(Math.min(field_72340_a, o.field_72340_a), Math.min(field_72338_b, o.field_72338_b), Math.min(field_72339_c, o.field_72339_c), Math.max(field_72336_d, o.field_72336_d), Math.max(field_72337_e, o.field_72337_e), Math.max(field_72334_f, o.field_72334_f));
    }
    /** getCenter */
    public Vec3d func_189972_c() {
        return new Vec3d(field_72340_a + (field_72336_d - field_72340_a) * 0.5D, field_72338_b + (field_72337_e - field_72338_b) * 0.5D, field_72339_c + (field_72334_f - field_72339_c) * 0.5D);
    }
    @Override public boolean equals(Object o) {
        return o instanceof AxisAlignedBB b && Double.compare(b.field_72340_a, field_72340_a) == 0 && Double.compare(b.field_72338_b, field_72338_b) == 0 && Double.compare(b.field_72339_c, field_72339_c) == 0
                && Double.compare(b.field_72336_d, field_72336_d) == 0 && Double.compare(b.field_72337_e, field_72337_e) == 0 && Double.compare(b.field_72334_f, field_72334_f) == 0;
    }
    @Override public int hashCode() { return java.util.Arrays.hashCode(new double[] {field_72340_a, field_72338_b, field_72339_c, field_72336_d, field_72337_e, field_72334_f}); }
    @Override public String toString() { return "box[" + field_72340_a + ", " + field_72338_b + ", " + field_72339_c + " -> " + field_72336_d + ", " + field_72337_e + ", " + field_72334_f + "]"; }
    /** calculateXOffset: how far "other" may move along x (by at most "offset") before touching this box */
    public double func_72316_a(AxisAlignedBB o, double offset) {
        if (o.field_72337_e > field_72338_b && o.field_72338_b < field_72337_e && o.field_72334_f > field_72339_c && o.field_72339_c < field_72334_f) {
            if (offset > 0 && o.field_72336_d <= field_72340_a) offset = Math.min(offset, field_72340_a - o.field_72336_d);
            else if (offset < 0 && o.field_72340_a >= field_72336_d) offset = Math.max(offset, field_72336_d - o.field_72340_a);
        }
        return offset;
    }
    /** calculateYOffset */
    public double func_72323_b(AxisAlignedBB o, double offset) {
        if (o.field_72336_d > field_72340_a && o.field_72340_a < field_72336_d && o.field_72334_f > field_72339_c && o.field_72339_c < field_72334_f) {
            if (offset > 0 && o.field_72337_e <= field_72338_b) offset = Math.min(offset, field_72338_b - o.field_72337_e);
            else if (offset < 0 && o.field_72338_b >= field_72337_e) offset = Math.max(offset, field_72337_e - o.field_72338_b);
        }
        return offset;
    }
    /** calculateZOffset */
    public double func_72322_c(AxisAlignedBB o, double offset) {
        if (o.field_72336_d > field_72340_a && o.field_72340_a < field_72336_d && o.field_72337_e > field_72338_b && o.field_72338_b < field_72337_e) {
            if (offset > 0 && o.field_72334_f <= field_72339_c) offset = Math.min(offset, field_72339_c - o.field_72334_f);
            else if (offset < 0 && o.field_72339_c >= field_72334_f) offset = Math.max(offset, field_72334_f - o.field_72339_c);
        }
        return offset;
    }
    /** calculateIntercept, as 1.12.2: where the segment a->b first enters this box, with the face it enters by; null if it misses */
    public legacybridge.v1122.net.minecraft.util.math.RayTraceResult func_72327_a(Vec3d a, Vec3d b) {
        Vec3d best = null;
        legacybridge.v1122.net.minecraft.util.EnumFacing side = null;
        double[] bounds = {field_72340_a, field_72336_d, field_72338_b, field_72337_e, field_72339_c, field_72334_f};
        legacybridge.v1122.net.minecraft.util.EnumFacing[] faces = {legacybridge.v1122.net.minecraft.util.EnumFacing.WEST, legacybridge.v1122.net.minecraft.util.EnumFacing.EAST,
                legacybridge.v1122.net.minecraft.util.EnumFacing.DOWN, legacybridge.v1122.net.minecraft.util.EnumFacing.UP, legacybridge.v1122.net.minecraft.util.EnumFacing.NORTH, legacybridge.v1122.net.minecraft.util.EnumFacing.SOUTH};
        double[] from = {a.field_72450_a, a.field_72448_b, a.field_72449_c}, d = {b.field_72450_a - a.field_72450_a, b.field_72448_b - a.field_72448_b, b.field_72449_c - a.field_72449_c};
        for (int f = 0; f < 6; f++) {
            int axis = f / 2;
            if (d[axis] * d[axis] < 1.0E-7D) continue;
            double t = (bounds[f] - from[axis]) / d[axis];
            if (t < 0 || t > 1) continue;
            double[] p = {from[0] + d[0] * t, from[1] + d[1] * t, from[2] + d[2] * t};
            boolean inside = true;
            for (int o = 0; o < 3; o++) if (o != axis && (p[o] < bounds[o * 2] || p[o] > bounds[o * 2 + 1])) inside = false;
            if (!inside) continue;
            Vec3d hit = new Vec3d(p[0], p[1], p[2]);
            if (best == null || a.func_72436_e(hit) < a.func_72436_e(best)) { best = hit; side = faces[f]; }
        }
        return best == null ? null : new legacybridge.v1122.net.minecraft.util.math.RayTraceResult(best, side);
    }
    // ---- added by tools/stubgen --merge
    /** contract: the side the vector points to pulled in by it */
    public AxisAlignedBB func_191195_a(double x, double y, double z) {
        return new AxisAlignedBB(field_72340_a - Math.min(x, 0), field_72338_b - Math.min(y, 0), field_72339_c - Math.min(z, 0), field_72336_d - Math.max(x, 0), field_72337_e - Math.max(y, 0), field_72334_f - Math.max(z, 0));
    }
    /** setMaxY */
    public legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB func_186666_e(double p0) { return new AxisAlignedBB(field_72340_a, field_72338_b, field_72339_c, field_72336_d, p0, field_72334_f); }
    /** getAverageEdgeLength */
    public double func_72320_b() { return (field_72336_d - field_72340_a + field_72337_e - field_72338_b + field_72334_f - field_72339_c) / 3.0D; }
    // ---- added by tools/stubgen --merge
    /** hasNaN */
    public boolean func_181656_b() { return Double.isNaN(field_72340_a) || Double.isNaN(field_72338_b) || Double.isNaN(field_72339_c) || Double.isNaN(field_72336_d) || Double.isNaN(field_72337_e) || Double.isNaN(field_72334_f); }
}
