package legacybridge.v1122.net.minecraft.pathfinding;

import legacybridge.v1122.net.minecraft.util.math.Vec3d;

/** Paths of swimming mobs: through the water, round what is in the way. */
public class PathNavigateSwimmer extends PathNavigate {
    public PathNavigateSwimmer(legacybridge.v1122.net.minecraft.entity.EntityLiving mob, legacybridge.v1122.net.minecraft.world.World world) { super(mob, world); }
    @Override protected PathFinder func_179679_a() { return new PathFinder(new SwimNodeProcessor()); }
    /** canNavigate */
    @Override protected boolean func_75485_k() { return func_75506_l(); }
    /** getEntityPosition: its middle */
    @Override protected Vec3d func_75502_i() { return new Vec3d(field_75515_a.field_70165_t, field_75515_a.field_70163_u + field_75515_a.field_70131_O * 0.5, field_75515_a.field_70161_v); }
    /** pathFollow: on when a point is reached, and straight to the furthest of the next six in sight */
    @Override protected void func_75508_h() {
        var at = func_75502_i();
        float reach = field_75515_a.field_70130_N * field_75515_a.field_70130_N;
        if (at.func_72436_e(field_75514_c.func_75881_a(field_75515_a, field_75514_c.func_75873_e())) < reach) field_75514_c.func_75875_a();
        for (int i = Math.min(field_75514_c.func_75873_e() + 6, field_75514_c.func_75874_d() - 1); i > field_75514_c.func_75873_e(); i--) {
            var next = field_75514_c.func_75881_a(field_75515_a, i);
            if (next.func_72436_e(at) <= 36 && func_75493_a(at, next, 0, 0, 0)) { field_75514_c.func_75872_c(i); break; }
        }
        func_179677_a(at);
    }
    /** isDirectPathBetweenPoints */
    @Override protected boolean func_75493_a(Vec3d from, Vec3d to, int sizeX, int sizeY, int sizeZ) {
        var hit = field_75513_b.func_147447_a(from, new Vec3d(to.field_72450_a, to.field_72448_b + field_75515_a.field_70131_O * 0.5, to.field_72449_c), false, true, false);
        return hit == null || hit.field_72313_a == legacybridge.v1122.net.minecraft.util.math.RayTraceResult.Type.MISS;
    }
    /** canEntityStandOnPos: a swimmer only needs room */
    @Override public boolean func_188555_b(legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return !field_75513_b.func_180495_p(pos).func_185913_b(); }
}
