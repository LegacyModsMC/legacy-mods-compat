// Started as a GENERATED STUB (tools/stubgen); hand-implemented: A* over the points a NodeProcessor offers (a mod's own for its flying mobs and golems).
package legacybridge.v1122.net.minecraft.pathfinding;

import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.entity.EntityLiving;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;

public class PathFinder {
    private static final int STEPS = 200; // as 1.12.2: points looked at before it settles for the nearest one
    private final PathPoint[] options = new PathPoint[32];
    private NodeProcessor nodes;

    public PathFinder(NodeProcessor nodes) { this.nodes = nodes; }
    protected PathFinder() {}

    /** The way there, or to the nearest point reached; null when it can't move at all. */
    public Path legacyBridgeFind(World world, EntityLiving mob, double x, double y, double z, float range) {
        nodes.func_186315_a(new Blocks(world), mob);
        try {
            var start = nodes.func_186318_b();
            var goal = nodes.func_186325_a(x, y, z);
            return start == null || goal == null ? null : search(start, goal, range);
        } finally { nodes.func_176163_a(); }
    }

    private Path search(PathPoint start, PathPoint goal, float range) {
        var open = new java.util.PriorityQueue<PathPoint>((p, q) -> Float.compare(p.field_75834_g, q.field_75834_g)); // nearest in all: way so far + way left
        start.field_75836_e = 0F;
        start.field_75834_g = apart(start, goal);
        open.add(start);
        var best = start;
        for (int n = 0; n < STEPS && !open.isEmpty(); n++) {
            var cur = open.poll();
            if (cur.field_75839_a == goal.field_75839_a && cur.field_75837_b == goal.field_75837_b && cur.field_75838_c == goal.field_75838_c) { best = cur; break; }
            if (apart(cur, goal) < apart(best, goal)) best = cur;
            cur.field_75842_i = true;
            int count = nodes.func_186320_a(options, cur, goal, range);
            for (int i = 0; i < count; i++) {
                var next = options[i];
                float step = apart(cur, next), way = cur.field_75836_e + step + next.field_186286_l;
                if (next.field_75842_i || cur.field_186284_j + step >= range || next.field_75841_h != null && way >= next.field_75836_e) continue;
                open.remove(next); // before its place in the queue changes
                next.field_186284_j = cur.field_186284_j + step;
                next.field_75841_h = cur;
                next.field_75836_e = way;
                next.field_75834_g = way + apart(next, goal);
                open.add(next);
            }
        }
        if (best == start) return null;
        var way = new java.util.ArrayList<PathPoint>();
        for (var p = best; p != null; p = p.field_75841_h) way.add(0, p);
        return new Path(way.toArray(new PathPoint[0]));
    }

    private static float apart(PathPoint a, PathPoint b) {
        return Math.abs(a.field_75839_a - b.field_75839_a) + Math.abs(a.field_75837_b - b.field_75837_b) + Math.abs(a.field_75838_c - b.field_75838_c);
    }

    /** The world, each block read once a search: a big mob's body covers the same blocks from many points. */
    private static final class Blocks extends legacybridge.v1122.net.minecraft.world.ChunkCache {
        private final java.util.HashMap<BlockPos, IBlockState> seen = new java.util.HashMap<>();
        Blocks(World world) { super(world, null, null, 0); }
        @Override public IBlockState func_180495_p(BlockPos pos) {
            var s = seen.get(pos);
            if (s == null) seen.put(pos.func_185334_h(), s = super.func_180495_p(pos)); // toImmutable: mods ask with one moving position
            return s;
        }
    }
}
