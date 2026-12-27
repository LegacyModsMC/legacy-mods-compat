// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21/K26: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIHurtByTarget extends EntityAITarget {
    private final boolean entityCallsForHelp;
    private int revengeTimerOld;
    private final Class[] excluded;
    public EntityAIHurtByTarget(legacybridge.v1122.net.minecraft.entity.EntityCreature creature, boolean callHelp, Class... excluded) { super(creature, true, false); entityCallsForHelp = callHelp; this.excluded = excluded; func_75248_a(1); }
    protected EntityAIHurtByTarget() { this(null, false); }
    @Override public boolean func_75250_a() {
        int t = field_75299_d.func_142015_aE();
        var r = field_75299_d.func_70643_av();
        return t != revengeTimerOld && r != null && func_75296_a(r, false);
    }
    @Override public void func_75249_e() {
        field_75299_d.func_70624_b(field_75299_d.func_70643_av());
        field_188509_g = field_75299_d.func_70638_az();
        revengeTimerOld = field_75299_d.func_142015_aE();
        field_188510_h = 300;
        if (entityCallsForHelp) func_190105_f();
        super.func_75249_e();
    }
    /** alertOthers: its own kind nearby, if they have no target yet */
    protected void func_190105_f() {
        double d = func_111175_f();
        var by = field_75299_d.func_70643_av();
        var near = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(field_75299_d.field_70165_t, field_75299_d.field_70163_u, field_75299_d.field_70161_v,
                field_75299_d.field_70165_t + 1, field_75299_d.field_70163_u + 1, field_75299_d.field_70161_v + 1).func_72314_b(d, 10, d);
        for (Object o : field_75299_d.field_70170_p.func_72872_a(field_75299_d.getClass(), near)) {
            var other = (legacybridge.v1122.net.minecraft.entity.EntityCreature) o;
            if (other == field_75299_d || other.func_70638_az() != null || other.func_184191_r(by)) continue;
            if (field_75299_d instanceof legacybridge.v1122.net.minecraft.entity.passive.EntityTameable t && t.func_70902_q() != ((legacybridge.v1122.net.minecraft.entity.passive.EntityTameable) other).func_70902_q()) continue;
            if (!java.util.Arrays.asList(excluded).contains(other.getClass())) func_179446_a(other, by);
        }
    }
    /** setEntityAttackTarget */
    protected void func_179446_a(legacybridge.v1122.net.minecraft.entity.EntityCreature other, legacybridge.v1122.net.minecraft.entity.EntityLivingBase target) { other.func_70624_b(target); }
}
