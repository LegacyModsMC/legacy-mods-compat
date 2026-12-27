package legacybridge.v1122.net.minecraft.util.math;

/** 1.12's Rotations: three angles in degrees (armour stand poses; Portal Gun's projectile direction). */
public class Rotations {
    protected final float x, y, z;
    public Rotations(float x, float y, float z) {
        this.x = Float.isInfinite(x) || Float.isNaN(x) ? 0 : x % 360f;
        this.y = Float.isInfinite(y) || Float.isNaN(y) ? 0 : y % 360f;
        this.z = Float.isInfinite(z) || Float.isNaN(z) ? 0 : z % 360f;
    }
    protected Rotations() { this(0, 0, 0); }
    public float func_179415_b() { return x; }
    public float func_179416_c() { return y; }
    public float func_179413_d() { return z; }
    @Override public boolean equals(Object o) { return o instanceof Rotations r && x == r.x && y == r.y && z == r.z; }
    @Override public int hashCode() { return Float.hashCode(x) * 961 + Float.hashCode(y) * 31 + Float.hashCode(z); }
}
