// Started as a GENERATED STUB (tools/stubgen); hand-implemented (K26: A* path finding): a list of points the entity walks along.
package legacybridge.v1122.net.minecraft.pathfinding;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Path {
    private legacybridge.v1122.net.minecraft.pathfinding.PathPoint[] points;
    private int index, length;
    public Path(legacybridge.v1122.net.minecraft.pathfinding.PathPoint[] points) { this.points = points; this.length = points.length; }
    /** incrementPathIndex */
    public void func_75875_a() { index++; }
    /** isFinished */
    public boolean func_75879_b() { return index >= length; }
    /** getFinalPathPoint */
    public legacybridge.v1122.net.minecraft.pathfinding.PathPoint func_75870_c() { return length > 0 ? points[length - 1] : null; }
    /** getPathPointFromIndex */
    public legacybridge.v1122.net.minecraft.pathfinding.PathPoint func_75877_a(int i) { return points[i]; }
    /** setPoint */
    public void func_186309_a(int i, legacybridge.v1122.net.minecraft.pathfinding.PathPoint p) { points[i] = p; }
    /** getCurrentPathLength */
    public int func_75874_d() { return length; }
    /** setCurrentPathLength */
    public void func_75871_b(int n) { length = n; }
    /** getCurrentPathIndex */
    public int func_75873_e() { return index; }
    /** setCurrentPathIndex */
    public void func_75872_c(int i) { index = i; }
    /** getVectorFromIndex: the middle of that block's floor, as the entity's width needs */
    public legacybridge.v1122.net.minecraft.util.math.Vec3d func_75881_a(legacybridge.v1122.net.minecraft.entity.Entity e, int i) {
        double w = (int) (e.field_70130_N + 1F) * 0.5;
        return new legacybridge.v1122.net.minecraft.util.math.Vec3d(points[i].field_75839_a + w, points[i].field_75837_b, points[i].field_75838_c + w);
    }
    /** getPosition */
    public legacybridge.v1122.net.minecraft.util.math.Vec3d func_75878_a(legacybridge.v1122.net.minecraft.entity.Entity e) { return func_75881_a(e, index); }
    /** isSamePath */
    public boolean func_75876_a(Path o) {
        if (o == null || o.points.length != points.length) return false;
        for (int i = 0; i < points.length; i++) if (!points[i].equals(o.points[i])) return false;
        return true;
    }
    protected Path() {}
}
