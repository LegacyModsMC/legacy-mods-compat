// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21/K26: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIAttackRanged extends EntityAIBase {
    private final legacybridge.v1122.net.minecraft.entity.EntityLiving entityHost;
    private final legacybridge.v1122.net.minecraft.entity.IRangedAttackMob rangedAttackEntityHost;
    private legacybridge.v1122.net.minecraft.entity.EntityLivingBase attackTarget;
    private int rangedAttackTime = -1;
    private final double entityMoveSpeed;
    private int seeTime;
    private final int attackIntervalMin, maxRangedAttackTime;
    private final float attackRadius, maxAttackDistance;
    public EntityAIAttackRanged(legacybridge.v1122.net.minecraft.entity.IRangedAttackMob attacker, double moveSpeed, int interval, float maxDist) { this(attacker, moveSpeed, interval, interval, maxDist); }
    public EntityAIAttackRanged(legacybridge.v1122.net.minecraft.entity.IRangedAttackMob attacker, double moveSpeed, int intervalMin, int intervalMax, float maxDist) {
        rangedAttackEntityHost = attacker; entityHost = (legacybridge.v1122.net.minecraft.entity.EntityLiving) attacker; entityMoveSpeed = moveSpeed;
        attackIntervalMin = intervalMin; maxRangedAttackTime = intervalMax; attackRadius = maxDist; maxAttackDistance = maxDist * maxDist; func_75248_a(3);
    }
    protected EntityAIAttackRanged() { this(null, 1D, 0, 0, 0F); }
    @Override public boolean func_75250_a() { var t = entityHost.func_70638_az(); if (t == null || !t.func_70089_S()) return false; attackTarget = t; return true; }
    @Override public boolean func_75253_b() { return func_75250_a() || !entityHost.func_70661_as().func_75500_f(); }
    @Override public void func_75251_c() { attackTarget = null; seeTime = 0; rangedAttackTime = -1; }
    @Override public void func_75246_d() {
        double d = entityHost.func_70092_e(attackTarget.field_70165_t, attackTarget.func_174813_aQ().field_72338_b, attackTarget.field_70161_v);
        boolean sees = entityHost.func_70635_at().func_75522_a(attackTarget);
        if (sees) ++seeTime; else seeTime = 0;
        if (d <= (double) maxAttackDistance && seeTime >= 20) entityHost.func_70661_as().func_75499_g();
        else entityHost.func_70661_as().func_75497_a(attackTarget, entityMoveSpeed);
        entityHost.func_70671_ap().func_75651_a(attackTarget, 30F, 30F);
        if (--rangedAttackTime == 0) {
            if (!sees) return;
            float f = (float) Math.sqrt(d) / attackRadius;
            float lvt = Math.max(0.1F, Math.min(f, 1F));
            rangedAttackEntityHost.func_82196_d(attackTarget, lvt);
            rangedAttackTime = (int) (f * (float) (maxRangedAttackTime - attackIntervalMin) + (float) attackIntervalMin);
        } else if (rangedAttackTime < 0) {
            float f = (float) Math.sqrt(d) / attackRadius;
            rangedAttackTime = (int) (f * (float) (maxRangedAttackTime - attackIntervalMin) + (float) attackIntervalMin);
        }
    }
}
