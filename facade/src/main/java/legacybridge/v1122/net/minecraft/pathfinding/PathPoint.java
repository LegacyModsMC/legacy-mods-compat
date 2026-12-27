// Started as a GENERATED STUB (tools/stubgen); hand-implemented (K26: A* path finding).
package legacybridge.v1122.net.minecraft.pathfinding;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PathPoint {
    public int field_75839_a, field_75837_b, field_75838_c;   // x, y, z
    public int field_75835_d = -1;                             // index in the open set
    public float field_75836_e, field_75833_f, field_75834_g;  // totalPathDistance, distanceToNext, distanceToTarget
    public legacybridge.v1122.net.minecraft.pathfinding.PathPoint field_75841_h; // previous
    public boolean field_75842_i;                              // visited
    public float field_186284_j, field_186285_k;               // distanceFromOrigin, cost
    public float field_186286_l;                               // costMalus
    public legacybridge.v1122.net.minecraft.pathfinding.PathNodeType field_186287_m = legacybridge.v1122.net.minecraft.pathfinding.PathNodeType.BLOCKED;
    public PathPoint(int x, int y, int z) { field_75839_a = x; field_75837_b = y; field_75838_c = z; }
    /** cloneMove */
    public legacybridge.v1122.net.minecraft.pathfinding.PathPoint func_186283_a(int x, int y, int z) {
        var p = new PathPoint(x, y, z);
        p.field_75835_d = field_75835_d; p.field_75836_e = field_75836_e; p.field_75833_f = field_75833_f; p.field_75834_g = field_75834_g; p.field_75841_h = field_75841_h;
        p.field_75842_i = field_75842_i; p.field_186284_j = field_186284_j; p.field_186285_k = field_186285_k; p.field_186286_l = field_186286_l; p.field_186287_m = field_186287_m;
        return p;
    }
    /** distanceTo */
    public float func_75829_a(legacybridge.v1122.net.minecraft.pathfinding.PathPoint o) {
        float dx = o.field_75839_a - field_75839_a, dy = o.field_75837_b - field_75837_b, dz = o.field_75838_c - field_75838_c;
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
    /** distanceToSquared */
    public float func_75832_b(legacybridge.v1122.net.minecraft.pathfinding.PathPoint o) {
        float dx = o.field_75839_a - field_75839_a, dy = o.field_75837_b - field_75837_b, dz = o.field_75838_c - field_75838_c;
        return dx * dx + dy * dy + dz * dz;
    }
    @Override public boolean equals(Object o) { return o instanceof PathPoint p && p.field_75839_a == field_75839_a && p.field_75837_b == field_75837_b && p.field_75838_c == field_75838_c; }
    @Override public int hashCode() { return (field_75837_b & 255) | ((field_75839_a & 32767) << 8) | ((field_75838_c & 32767) << 24) | (field_75839_a < 0 ? Integer.MIN_VALUE : 0) | (field_75838_c < 0 ? 32768 : 0); }
    @Override public String toString() { return field_75839_a + ", " + field_75837_b + ", " + field_75838_c; }
    protected PathPoint() {}
}
