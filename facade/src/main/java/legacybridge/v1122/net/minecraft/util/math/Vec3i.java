// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (pure math).
package legacybridge.v1122.net.minecraft.util.math;

/** 1.12.2 immutable integer vector. Methods go through the getters so MutableBlockPos works. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Vec3i implements java.lang.Comparable<legacybridge.v1122.net.minecraft.util.math.Vec3i> {
    /** 1.12.2 Vec3i.NULL_VECTOR. */
    public static final Vec3i field_177959_e = new Vec3i(0, 0, 0);

    private final int x, y, z;

    public Vec3i(int x, int y, int z) { this.x = x; this.y = y; this.z = z; }

    public Vec3i(double x, double y, double z) { this((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z)); }

    protected Vec3i() { this(0, 0, 0); }

    public boolean equals(java.lang.Object p0) {
        if (this == p0) return true;
        if (!(p0 instanceof Vec3i v)) return false;
        return getX() == v.getX() && getY() == v.getY() && getZ() == v.getZ();
    }

    public int hashCode() { return (getY() + getZ() * 31) * 31 + getX(); }

    /** 1.12.2 order: by y, then z, then x. */
    public int compareTo(Vec3i p0) {
        if (getY() == p0.getY()) return getZ() == p0.getZ() ? getX() - p0.getX() : getZ() - p0.getZ();
        return getY() - p0.getY();
    }

    /** getX */
    public int func_177958_n() { return x; }
    /** getY */
    public int func_177956_o() { return y; }
    /** getZ */
    public int func_177952_p() { return z; }

    // readable aliases for facade code (not 1.12.2 API: mods only see the SRG names)
    public final int getX() { return func_177958_n(); }
    public final int getY() { return func_177956_o(); }
    public final int getZ() { return func_177952_p(); }

    /** crossProduct */
    public Vec3i func_177955_d(Vec3i p0) {
        return new Vec3i(getY() * p0.getZ() - getZ() * p0.getY(), getZ() * p0.getX() - getX() * p0.getZ(),
                getX() * p0.getY() - getY() * p0.getX());
    }

    /** distanceSq(double, double, double) */
    public double func_177954_c(double p0, double p1, double p2) {
        double dx = getX() - p0, dy = getY() - p1, dz = getZ() - p2;
        return dx * dx + dy * dy + dz * dz;
    }

    /** distanceSqToCenter: distance from the CENTRE of this block. */
    public double func_177957_d(double p0, double p1, double p2) {
        double dx = getX() + 0.5D - p0, dy = getY() + 0.5D - p1, dz = getZ() + 0.5D - p2;
        return dx * dx + dy * dy + dz * dz;
    }

    /** distanceSq(Vec3i) */
    public double func_177951_i(Vec3i p0) { return func_177954_c(p0.getX(), p0.getY(), p0.getZ()); }

    /** e.g. "BlockPos{x=1, y=2, z=3}", as Guava's toStringHelper produced. */
    public java.lang.String toString() {
        return getClass().getSimpleName() + "{x=" + getX() + ", y=" + getY() + ", z=" + getZ() + "}";
    }
}
