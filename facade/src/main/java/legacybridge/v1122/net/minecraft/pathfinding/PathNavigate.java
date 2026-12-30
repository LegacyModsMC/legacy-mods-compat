// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.pathfinding;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class PathNavigate {
    public legacybridge.v1122.net.minecraft.entity.EntityLiving field_75515_a;
    public legacybridge.v1122.net.minecraft.world.World field_75513_b;
    public legacybridge.v1122.net.minecraft.pathfinding.Path field_75514_c;
    public legacybridge.v1122.net.minecraft.pathfinding.NodeProcessor field_179695_a;
    public PathNavigate(legacybridge.v1122.net.minecraft.entity.EntityLiving entity, legacybridge.v1122.net.minecraft.world.World world) { field_75515_a = entity; field_75513_b = world; finder = func_179679_a(); }
    /** the mod's own way of finding paths (flying mobs, golems) or a swimmer's; null = the bridge's walk over the ground, below */
    private legacybridge.v1122.net.minecraft.pathfinding.PathFinder finder;
    // K26: a block-grid A* (4 neighbours; one block up, up to three down) over the world's collision boxes; the entity follows the points through the
    // move helper. Water, fire and cacti cost what 1.12.2's WalkNodeProcessor charged (the mob's own getPathPriority); lava is never entered;
    // wooden doors are walked through when open, or closed for a mob that opens them. A walker doesn't swim: deep water has no floor;
    // when no walkable route is found (flying or swimming mobs, an unloaded target) it falls back to the straight line of D21.
    private double legacyBridgeX, legacyBridgeY, legacyBridgeZ, legacyBridgeSpeed = 1.0;
    private boolean legacyBridgeActive, legacyBridgeStraight;
    private int legacyBridgeStuck;
    private long legacyBridgeGoal = Long.MIN_VALUE;
    private int legacyBridgeAge;
    private void legacyBridgeStraightTo(double x, double y, double z, double speed) { legacyBridgeX = x; legacyBridgeY = y; legacyBridgeZ = z; legacyBridgeSpeed = speed; legacyBridgeActive = true; legacyBridgeStraight = true; field_75514_c = null; }
    private static long key(int x, int y, int z) { return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (y & 0xFFF); }
    private final java.util.HashMap<Long, Boolean> standCache = new java.util.HashMap<>();

    /** the entity's feet fit in this block (as tall as it is) and the block under it holds it up */
    private boolean canStand(int x, int y, int z) {
        return standCache.computeIfAbsent(key(x, y, z), k -> {
            var e = field_75515_a;
            double hw = Math.min(0.45, e.field_70130_N / 2), h = Math.max(1, Math.ceil(e.field_70131_O));
            var body = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(x + 0.5 - hw, y + 0.01, z + 0.5 - hw, x + 0.5 + hw, y + h - 0.01, z + 0.5 + hw);
            int door = field_75513_b.legacyBridgeDoor(x, y, z);
            if (door >= 0 && field_75513_b.legacyBridgeDoor(x, y - 1, z) < 0 && legacyBridgeThroughDoor(door == 1)) {} // the doorway itself
            else if (!field_75513_b.func_184144_a(null, body).isEmpty()) return false;
            var floor = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(x + 0.5 - hw, y - 0.5, z + 0.5 - hw, x + 0.5 + hw, y - 0.01, z + 0.5 + hw);
            return !field_75513_b.func_184144_a(null, floor).isEmpty();
        });
    }

    /** An open door is walked through by those that enter doors; a closed one by those that also open them. */
    protected boolean legacyBridgeThroughDoor(boolean open) { return false; }

    private final java.util.HashMap<Long, Float> costCache = new java.util.HashMap<>();

    /** what standing there costs on top of the step; below 0 = never */
    private float cost(int x, int y, int z) {
        return costCache.computeIfAbsent(key(x, y, z), k -> {
            var here = material(x, y, z);
            var type = here == legacybridge.v1122.net.minecraft.block.material.Material.field_151586_h ? PathNodeType.WATER
                    : here == legacybridge.v1122.net.minecraft.block.material.Material.field_151587_i ? PathNodeType.LAVA
                    : here == legacybridge.v1122.net.minecraft.block.material.Material.field_151581_o ? PathNodeType.DAMAGE_FIRE : null;
            if (type == null) for (int[] d : SIDES) {
                var next = material(x + d[0], y, z + d[1]);
                if (next == legacybridge.v1122.net.minecraft.block.material.Material.field_151581_o || next == legacybridge.v1122.net.minecraft.block.material.Material.field_151587_i) type = PathNodeType.DANGER_FIRE;
                else if (type == null && next == legacybridge.v1122.net.minecraft.block.material.Material.field_151570_A) type = PathNodeType.DANGER_CACTUS;
            }
            return type == null ? 0F : field_75515_a.func_184643_a(type);
        });
    }
    private legacybridge.v1122.net.minecraft.block.material.Material material(int x, int y, int z) {
        return field_75513_b.func_180495_p(new legacybridge.v1122.net.minecraft.util.math.BlockPos(x, y, z)).func_185904_a();
    }
    private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    /** A* from the entity's feet block to (gx, gy, gz); the best point reached when the goal cannot be; null when the entity cannot move at all */
    protected legacybridge.v1122.net.minecraft.pathfinding.Path legacyBridgeFind(int gx, int gy, int gz) {
        var e = field_75515_a;
        standCache.clear();
        costCache.clear();
        int sx = (int) Math.floor(e.field_70165_t), sy = (int) Math.floor(e.field_70163_u + 0.01), sz = (int) Math.floor(e.field_70161_v);
        // the same search from the same block found nothing within the last second: a stuck mob's goals ask again every few ticks
        long from = key(sx, sy, sz), to = key(gx, gy, gz), now = field_75513_b.func_82737_E();
        if (from == noWayFrom && to == noWayTo && now > noWayAt && now - noWayAt < 20) return null;
        var path = legacyBridgeSearch(gx, gy, gz, sx, sy, sz);
        if (path == null) { noWayFrom = from; noWayTo = to; noWayAt = now; }
        return path;
    }
    private long noWayFrom, noWayTo, noWayAt = Long.MIN_VALUE / 2;

    /** distanceManhattan, as 1.12.2's search: with steps along the axes only, it goes straight over open ground instead of flooding it. */
    private static float left(PathPoint p, PathPoint goal) {
        return Math.abs(goal.field_75839_a - p.field_75839_a) + Math.abs(goal.field_75837_b - p.field_75837_b) + Math.abs(goal.field_75838_c - p.field_75838_c);
    }

    private float legacyBridgeRange() { return (float) Math.max(16, Math.min(64, field_75515_a.func_110148_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111265_b) == null ? 32 : field_75515_a.func_110148_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111265_b).func_111126_e())); }
    private legacybridge.v1122.net.minecraft.pathfinding.Path legacyBridgeSearch(int gx, int gy, int gz, int sx, int sy, int sz) {
        var e = field_75515_a;
        if (finder != null) return !func_75485_k() ? null : finder.legacyBridgeFind(field_75513_b, e, gx + 0.5, gy, gz + 0.5, legacyBridgeRange());
        if (!canStand(sx, sy, sz)) return null; // in the air or inside something: no ground to plan from
        double range = legacyBridgeRange();
        var open = new java.util.PriorityQueue<legacybridge.v1122.net.minecraft.pathfinding.PathPoint>((p, q) -> Float.compare(p.field_75834_g + p.field_75836_e, q.field_75834_g + q.field_75836_e));
        var all = new java.util.HashMap<Long, legacybridge.v1122.net.minecraft.pathfinding.PathPoint>();
        var start = new legacybridge.v1122.net.minecraft.pathfinding.PathPoint(sx, sy, sz);
        var goal = new legacybridge.v1122.net.minecraft.pathfinding.PathPoint(gx, gy, gz);
        start.field_75834_g = left(start, goal);
        open.add(start); all.put(key(sx, sy, sz), start);
        legacybridge.v1122.net.minecraft.pathfinding.PathPoint best = start, end = null;
        for (int n = 0; n < 400 && !open.isEmpty(); n++) { // 1.12.2 gave up after 200 points, but it also stepped diagonally, which takes two of these
            var cur = open.poll();
            if (cur.field_75842_i) continue;
            cur.field_75842_i = true;
            if (cur.field_75839_a == gx && cur.field_75838_c == gz && Math.abs(cur.field_75837_b - gy) <= 1) { end = cur; break; }
            if (cur.field_75834_g < best.field_75834_g) best = cur;
            for (int[] d : SIDES) for (int dy : new int[]{0, 1, -1, -2, -3}) {
                int nx = cur.field_75839_a + d[0], ny = cur.field_75837_b + dy, nz = cur.field_75838_c + d[1];
                if (Math.abs(nx - sx) > range || Math.abs(nz - sz) > range) continue;
                if (dy == 1 && !canStand(cur.field_75839_a, cur.field_75837_b + 1, cur.field_75838_c)) continue; // headroom to step up (the jump)
                if (!canStand(nx, ny, nz)) continue;
                if (dy < 0 && !field_75513_b.func_184144_a(null, new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(nx + 0.2, ny + 0.01, nz + 0.2, nx + 0.8, cur.field_75837_b + Math.ceil(e.field_70131_O) - 0.01, nz + 0.8)).isEmpty()) continue; // the column to drop through is clear
                float extra = cost(nx, ny, nz);
                if (extra < 0) continue;
                var nb = all.computeIfAbsent(key(nx, ny, nz), k -> new legacybridge.v1122.net.minecraft.pathfinding.PathPoint(nx, ny, nz));
                float g = cur.field_75836_e + 1F + (dy != 0 ? 0.5F : 0F) + extra;
                if (nb.field_75842_i || (nb.field_75841_h != null && g >= nb.field_75836_e)) continue;
                nb.field_75841_h = cur; nb.field_75836_e = g; nb.field_75834_g = left(nb, goal);
                open.add(nb);
                if (nb.field_75834_g < best.field_75834_g) best = nb;
            }
        }
        var last = end != null ? end : best;
        if (last == start) return null;
        var list = new java.util.ArrayList<legacybridge.v1122.net.minecraft.pathfinding.PathPoint>();
        for (var p = last; p != null; p = p.field_75841_h) list.add(0, p);
        list.remove(0); // where it stands
        return list.isEmpty() ? null : new legacybridge.v1122.net.minecraft.pathfinding.Path(list.toArray(new legacybridge.v1122.net.minecraft.pathfinding.PathPoint[0]));
    }
    private boolean legacyBridgeStart(double x, double y, double z, double speed) {
        int gx = (int) Math.floor(x), gy = (int) Math.floor(y), gz = (int) Math.floor(z);
        long goal = key(gx, gy, gz);
        if (legacyBridgeActive && !legacyBridgeStraight && field_75514_c != null && goal == legacyBridgeGoal && legacyBridgeAge < 100) { legacyBridgeSpeed = speed; legacyBridgeAge++; return true; } // keep walking the same path
        var path = func_179680_a(new legacybridge.v1122.net.minecraft.util.math.BlockPos(gx, gy, gz)); // a mod's navigator may have its own (Thaumcraft's golems)
        legacyBridgeGoal = goal; legacyBridgeAge = 0;
        if (path == null && finder != null) { func_75499_g(); return false; }
        if (path == null) { legacyBridgeStraightTo(x, y, z, speed); return true; }
        func_75484_a(path, speed);
        return true;
    }
    /** getPathToXYZ */
    public legacybridge.v1122.net.minecraft.pathfinding.Path func_75488_a(double x, double y, double z) { return legacyBridgeFind((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z)); }
    /** getPathToEntityLiving */
    public legacybridge.v1122.net.minecraft.pathfinding.Path func_75494_a(legacybridge.v1122.net.minecraft.entity.Entity t) { return legacyBridgeFind((int) Math.floor(t.field_70165_t), (int) Math.floor(t.func_174813_aQ().field_72338_b), (int) Math.floor(t.field_70161_v)); }
    /** getPathToPos */
    public legacybridge.v1122.net.minecraft.pathfinding.Path func_179680_a(legacybridge.v1122.net.minecraft.util.math.BlockPos p) { return legacyBridgeFind(p.func_177958_n(), p.func_177956_o(), p.func_177952_p()); }
    /** setPath: start walking it */
    public boolean func_75484_a(legacybridge.v1122.net.minecraft.pathfinding.Path path, double speed) {
        if (path == null || path.func_75874_d() == 0) { func_75499_g(); return false; }
        if (path != field_75514_c) { stuckAt = totalTicks; stuckFrom = func_75502_i(); }
        field_75514_c = path; legacyBridgeSpeed = speed; legacyBridgeActive = true; legacyBridgeStraight = false; legacyBridgeStuck = 0;
        return true;
    }
    /** canEntityStandOnPos: a full block under it */
    public boolean func_188555_b(legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return field_75513_b.func_180495_p(pos.func_177977_b()).func_185913_b(); }
    /** tryMoveToXYZ */
    public boolean func_75492_a(double x, double y, double z, double speed) { return legacyBridgeStart(x, y, z, speed); }
    /** tryMoveToEntityLiving */
    public boolean func_75497_a(legacybridge.v1122.net.minecraft.entity.Entity target, double speed) { return legacyBridgeStart(target.field_70165_t, target.func_174813_aQ().field_72338_b, target.field_70161_v, speed); }
    /** getPath */
    public legacybridge.v1122.net.minecraft.pathfinding.Path func_75505_d() { return field_75514_c; }
    /** noPath */
    public boolean func_75500_f() { return !legacyBridgeActive; }
    /** clearPath */
    public void func_75499_g() { legacyBridgeActive = false; field_75514_c = null; legacyBridgeGoal = Long.MIN_VALUE; }
    /** setSpeed */
    public void func_75489_a(double speed) { legacyBridgeSpeed = speed; }
    /** onUpdateNavigation */
    public void func_75501_e() {
        if (!legacyBridgeActive) return;
        var e = field_75515_a;
        if (finder != null && field_75514_c != null) { followOwn(); return; }
        if (legacyBridgeStraight || field_75514_c == null) {
            double dx = legacyBridgeX - e.field_70165_t, dz = legacyBridgeZ - e.field_70161_v;
            if (dx * dx + dz * dz < 0.5 && (Math.abs(legacyBridgeY - e.field_70163_u) < 1.5 || e.field_70122_E && !e.func_189652_ae())) { legacyBridgeActive = false; return; } // a walker under or over its spot is done
            e.field_70765_h.func_75642_a(legacyBridgeX, legacyBridgeY, legacyBridgeZ, legacyBridgeSpeed);
            return;
        }
        var path = field_75514_c;
        if (path.func_75879_b()) { func_75499_g(); return; }
        var p = path.func_75881_a(e, path.func_75873_e());
        double dx = p.field_72450_a - e.field_70165_t, dz = p.field_72449_c - e.field_70161_v;
        if (dx * dx + dz * dz < 0.25 && Math.abs(p.field_72448_b - e.field_70163_u) < 1.5) { path.func_75875_a(); legacyBridgeStuck = 0; if (path.func_75879_b()) { func_75499_g(); return; } p = path.func_75881_a(e, path.func_75873_e()); }
        else if (++legacyBridgeStuck > 80) { func_75499_g(); return; } // no progress towards the next point: give up, the goal asks again
        e.field_70765_h.func_75642_a(p.field_72450_a, p.field_72448_b, p.field_72449_c, legacyBridgeSpeed);
    }
    protected legacybridge.v1122.net.minecraft.pathfinding.PathFinder func_179679_a() { return null; }
    private int totalTicks, stuckAt;
    private legacybridge.v1122.net.minecraft.util.math.Vec3d stuckFrom;

    /** A path of the mod's own finder is followed as 1.12.2 did, through the navigator's own pathFollow. */
    private void followOwn() {
        totalTicks++;
        if (func_75485_k()) func_75508_h();
        if (field_75514_c == null || field_75514_c.func_75879_b()) { func_75499_g(); return; }
        var p = field_75514_c.func_75878_a(field_75515_a);
        field_75515_a.field_70765_h.func_75642_a(p.field_72450_a, p.field_72448_b, p.field_72449_c, legacyBridgeSpeed);
    }
    /** pathFollow: on when a point is reached, and straight to the furthest one on this level that the navigator says it can walk to */
    protected void func_75508_h() {
        var e = field_75515_a;
        var at = func_75502_i();
        float reach = e.field_70130_N > 0.75F ? e.field_70130_N / 2F : 0.75F - e.field_70130_N / 2F;
        int now = field_75514_c.func_75873_e(), end = now;
        var p = field_75514_c.func_75881_a(e, now);
        if (Math.abs(e.field_70165_t - p.field_72450_a) < reach && Math.abs(e.field_70161_v - p.field_72449_c) < reach && Math.abs(e.field_70163_u - p.field_72448_b) < 1) field_75514_c.func_75872_c(++now);
        for (end = now; end < field_75514_c.func_75874_d() && field_75514_c.func_75877_a(end).field_75837_b == Math.floor(at.field_72448_b); ) end++;
        int wide = (int) Math.ceil(e.field_70130_N), high = (int) Math.ceil(e.field_70131_O);
        for (int i = end - 1; i > now; i--) if (func_75493_a(at, field_75514_c.func_75881_a(e, i), wide, high, wide)) { field_75514_c.func_75872_c(i); break; }
        func_179677_a(at);
    }
    /** checkForStuck: under a block and a half in five seconds, give up */
    protected void func_179677_a(legacybridge.v1122.net.minecraft.util.math.Vec3d at) {
        if (totalTicks - stuckAt <= 100) return;
        if (stuckFrom != null && at.func_72436_e(stuckFrom) < 2.25) func_75499_g();
        stuckAt = totalTicks;
        stuckFrom = at;
    }
    /** getEntityPosition */
    protected legacybridge.v1122.net.minecraft.util.math.Vec3d func_75502_i() { return new legacybridge.v1122.net.minecraft.util.math.Vec3d(field_75515_a.field_70165_t, field_75515_a.field_70163_u, field_75515_a.field_70161_v); }
    protected boolean func_75485_k() { return true; }
    /** isInLiquid */
    protected boolean func_75506_l() { return field_75515_a.func_70090_H() || field_75515_a.func_180799_ab(); }
    protected void func_75487_m() {}
    protected boolean func_75493_a(legacybridge.v1122.net.minecraft.util.math.Vec3d p0, legacybridge.v1122.net.minecraft.util.math.Vec3d p1, int p2, int p3, int p4) { return false; }
    protected PathNavigate() {}
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.pathfinding.NodeProcessor func_189566_q() {
        return field_179695_a; // getNodeProcessor
    }
}
