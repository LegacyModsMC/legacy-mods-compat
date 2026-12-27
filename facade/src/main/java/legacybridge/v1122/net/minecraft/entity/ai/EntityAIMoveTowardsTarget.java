package legacybridge.v1122.net.minecraft.entity.ai;

/** Walks to its attack target while that is within reach (iron golems). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIMoveTowardsTarget extends legacybridge.v1122.net.minecraft.entity.ai.EntityAIBase {
    private final legacybridge.v1122.net.minecraft.entity.EntityCreature mob;
    private final double speed;
    private final float reach;
    private legacybridge.v1122.net.minecraft.entity.EntityLivingBase target;
    private legacybridge.v1122.net.minecraft.util.math.Vec3d to;
    public EntityAIMoveTowardsTarget(legacybridge.v1122.net.minecraft.entity.EntityCreature mob, double speed, float reach) { this.mob = mob; this.speed = speed; this.reach = reach; func_75248_a(1); }
    @Override public boolean func_75250_a() {
        target = mob.func_70638_az();
        if (target == null || target.func_70068_e(mob) > (double) (reach * reach)) return false;
        to = legacybridge.v1122.net.minecraft.entity.ai.RandomPositionGenerator.func_75464_a(mob, 16, 7, new legacybridge.v1122.net.minecraft.util.math.Vec3d(target.field_70165_t, target.field_70163_u, target.field_70161_v));
        return to != null;
    }
    @Override public boolean func_75253_b() { return !mob.func_70661_as().func_75500_f() && target.func_70089_S() && target.func_70068_e(mob) < (double) (reach * reach); }
    @Override public void func_75251_c() { target = null; }
    @Override public void func_75249_e() { mob.func_70661_as().func_75492_a(to.field_72450_a, to.field_72448_b, to.field_72449_c, speed); }
}
