// Hand-written to 1.12.2 semantics (D21: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

/** A baby walks after the nearest adult of its class when it is 3 to 16 blocks away. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIFollowParent extends EntityAIBase {
    legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal field_75348_a; // childAnimal
    legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal field_75346_b; // parentAnimal
    double field_75347_c; // moveSpeed
    private int field_75345_d; // delayCounter
    public EntityAIFollowParent(legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal animal, double speed) { field_75348_a = animal; field_75347_c = speed; }
    @Override public boolean func_75250_a() {
        if (field_75348_a.func_70874_b() >= 0) return false;
        legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal best = null;
        double bestSq = Double.MAX_VALUE;
        for (Object o : field_75348_a.field_70170_p.func_72872_a(field_75348_a.getClass(), field_75348_a.func_174813_aQ().func_72314_b(8.0D, 4.0D, 8.0D))) {
            var a = (legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal) o;
            if (a.func_70874_b() < 0) continue;
            double d = field_75348_a.func_70068_e(a);
            if (d <= bestSq) { bestSq = d; best = a; }
        }
        if (best == null || bestSq < 9.0D) return false;
        field_75346_b = best;
        return true;
    }
    @Override public boolean func_75253_b() {
        if (field_75348_a.func_70874_b() >= 0 || !field_75346_b.func_70089_S()) return false;
        double d = field_75348_a.func_70068_e(field_75346_b);
        return d >= 9.0D && d <= 256.0D;
    }
    @Override public void func_75249_e() { field_75345_d = 0; }
    @Override public void func_75251_c() { field_75346_b = null; }
    @Override public void func_75246_d() { if (--field_75345_d <= 0) { field_75345_d = 10; field_75348_a.func_70661_as().func_75497_a(field_75346_b, field_75347_c); } }
}
