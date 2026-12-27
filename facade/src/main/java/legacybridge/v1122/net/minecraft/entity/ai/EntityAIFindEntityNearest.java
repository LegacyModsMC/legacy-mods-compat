// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (slime-like mobs hunting iron golems).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIFindEntityNearest extends legacybridge.v1122.net.minecraft.entity.ai.EntityAIBase {
    private legacybridge.v1122.net.minecraft.entity.EntityLiving mob;
    private java.lang.Class type;
    private legacybridge.v1122.net.minecraft.entity.EntityLivingBase found;
    public EntityAIFindEntityNearest(legacybridge.v1122.net.minecraft.entity.EntityLiving p0, java.lang.Class p1) { mob = p0; type = p1; }
    protected EntityAIFindEntityNearest() {}
    private double range() { return mob.func_110148_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111265_b).func_111126_e(); }
    @Override public boolean func_75250_a() {
        double r = range();
        found = null;
        for (Object o : mob.field_70170_p.func_72872_a(type, mob.func_174813_aQ().func_72314_b(r, 4D, r)))
            if (o instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase l && l != mob && l.func_70089_S() && (found == null || mob.func_70068_e(l) < mob.func_70068_e(found))) found = l;
        return found != null;
    }
    @Override public void func_75249_e() { mob.func_70624_b(found); }
    @Override public boolean func_75253_b() {
        legacybridge.v1122.net.minecraft.entity.EntityLivingBase t = mob.func_70638_az();
        double r = range();
        return t != null && t.func_70089_S() && mob.func_70068_e(t) <= r * r;
    }
    @Override public void func_75251_c() { mob.func_70624_b(null); }
}
