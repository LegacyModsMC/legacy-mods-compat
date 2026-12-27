// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util.math;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Vec3d {
    public double field_72450_a;
    public double field_72448_b;
    public double field_72449_c;
    public Vec3d(double x, double y, double z) {
        // 1.12.2 turns -0.0 into 0.0
        field_72450_a = x == -0.0D ? 0.0D : x; field_72448_b = y == -0.0D ? 0.0D : y; field_72449_c = z == -0.0D ? 0.0D : z;
    }
    public Vec3d(legacybridge.v1122.net.minecraft.util.math.Vec3i v) { this(v.func_177958_n(), v.func_177956_o(), v.func_177952_p()); }
    /** dotProduct */
    public double func_72430_b(legacybridge.v1122.net.minecraft.util.math.Vec3d v) { return field_72450_a * v.field_72450_a + field_72448_b * v.field_72448_b + field_72449_c * v.field_72449_c; }
    /** subtract */
    public legacybridge.v1122.net.minecraft.util.math.Vec3d func_178786_a(double x, double y, double z) { return func_72441_c(-x, -y, -z); }
    /** addVector */
    public legacybridge.v1122.net.minecraft.util.math.Vec3d func_72441_c(double x, double y, double z) { return new legacybridge.v1122.net.minecraft.util.math.Vec3d(field_72450_a + x, field_72448_b + y, field_72449_c + z); }
    /** distanceTo */
    public double func_72438_d(legacybridge.v1122.net.minecraft.util.math.Vec3d v) { return Math.sqrt(func_72436_e(v)); }
    /** squareDistanceTo */
    public double func_72436_e(legacybridge.v1122.net.minecraft.util.math.Vec3d v) { double dx = v.field_72450_a - field_72450_a, dy = v.field_72448_b - field_72448_b, dz = v.field_72449_c - field_72449_c; return dx * dx + dy * dy + dz * dz; }
    protected Vec3d() {}
    /** rotateYaw */
    public legacybridge.v1122.net.minecraft.util.math.Vec3d func_178785_b(float yaw) {
        float c = MathHelper.func_76134_b(yaw), sn = MathHelper.func_76126_a(yaw);
        return new legacybridge.v1122.net.minecraft.util.math.Vec3d(field_72450_a * c + field_72449_c * sn, field_72448_b, field_72449_c * c - field_72450_a * sn);
    }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.math.Vec3d field_186680_a = new Vec3d(0, 0, 0); // ZERO
    /** normalize */
    public legacybridge.v1122.net.minecraft.util.math.Vec3d func_72432_b() { double d = func_72433_c(); return d < 1.0E-4D ? field_186680_a : new legacybridge.v1122.net.minecraft.util.math.Vec3d(field_72450_a / d, field_72448_b / d, field_72449_c / d); }
    /** subtract */
    public legacybridge.v1122.net.minecraft.util.math.Vec3d func_178788_d(legacybridge.v1122.net.minecraft.util.math.Vec3d v) { return func_178786_a(v.field_72450_a, v.field_72448_b, v.field_72449_c); }
    /** add */
    public legacybridge.v1122.net.minecraft.util.math.Vec3d func_178787_e(legacybridge.v1122.net.minecraft.util.math.Vec3d v) { return func_72441_c(v.field_72450_a, v.field_72448_b, v.field_72449_c); }
    /** scale */
    public legacybridge.v1122.net.minecraft.util.math.Vec3d func_186678_a(double f) { return new legacybridge.v1122.net.minecraft.util.math.Vec3d(field_72450_a * f, field_72448_b * f, field_72449_c * f); }
    /** lengthVector */
    public double func_72433_c() { return Math.sqrt(field_72450_a * field_72450_a + field_72448_b * field_72448_b + field_72449_c * field_72449_c); }
    public boolean equals(java.lang.Object o) { return o instanceof legacybridge.v1122.net.minecraft.util.math.Vec3d v && Double.compare(v.field_72450_a, field_72450_a) == 0 && Double.compare(v.field_72448_b, field_72448_b) == 0 && Double.compare(v.field_72449_c, field_72449_c) == 0; }
    public int hashCode() { return java.util.Objects.hash(field_72450_a, field_72448_b, field_72449_c); }
    /** squareDistanceTo */
    public double func_186679_c(double p0, double p1, double p2) {
        double x = p0 - field_72450_a, y = p1 - field_72448_b, z = p2 - field_72449_c;
        return x * x + y * y + z * z;
    }
    /** rotatePitch */
    public legacybridge.v1122.net.minecraft.util.math.Vec3d func_178789_a(float p0) {
        float c = MathHelper.func_76134_b(p0), s = MathHelper.func_76126_a(p0);
        return new Vec3d(field_72450_a, field_72448_b * c + field_72449_c * s, field_72449_c * c - field_72448_b * s);
    }
    /** subtractReverse */
    public legacybridge.v1122.net.minecraft.util.math.Vec3d func_72444_a(legacybridge.v1122.net.minecraft.util.math.Vec3d p0) { return p0.func_178788_d(this); }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.util.math.Vec3d func_72431_c(legacybridge.v1122.net.minecraft.util.math.Vec3d p0) {
        return new Vec3d(field_72448_b * p0.field_72449_c - field_72449_c * p0.field_72448_b, field_72449_c * p0.field_72450_a - field_72450_a * p0.field_72449_c, field_72450_a * p0.field_72448_b - field_72448_b * p0.field_72450_a);
    }
    /** getIntermediateWithXValue: the point on the way to p0 at that x, null if there is none */
    public legacybridge.v1122.net.minecraft.util.math.Vec3d func_72429_b(legacybridge.v1122.net.minecraft.util.math.Vec3d p0, double p1) { return legacyBridgeAt(p0, p0.field_72450_a - field_72450_a, p1 - field_72450_a); }
    /** getIntermediateWithYValue */
    public legacybridge.v1122.net.minecraft.util.math.Vec3d func_72435_c(legacybridge.v1122.net.minecraft.util.math.Vec3d p0, double p1) { return legacyBridgeAt(p0, p0.field_72448_b - field_72448_b, p1 - field_72448_b); }
    /** getIntermediateWithZValue */
    public legacybridge.v1122.net.minecraft.util.math.Vec3d func_72434_d(legacybridge.v1122.net.minecraft.util.math.Vec3d p0, double p1) { return legacyBridgeAt(p0, p0.field_72449_c - field_72449_c, p1 - field_72449_c); }
    private Vec3d legacyBridgeAt(Vec3d to, double length, double part) {
        if (length * length < 1.0E-7D) return null;
        double f = part / length;
        return f >= 0D && f <= 1D ? func_178787_e(to.func_178788_d(this).func_186678_a(f)) : null;
    }
}
