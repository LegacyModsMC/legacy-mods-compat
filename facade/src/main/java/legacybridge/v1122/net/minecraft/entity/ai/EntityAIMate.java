// Hand-written to 1.12.2 semantics (D21: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

/** An animal in love walks to the nearest one of its kind also in love; after 3 seconds close by they make a baby (createChild).
 * shortcut: no breeding stats, advancement or XP orbs */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIMate extends EntityAIBase {
    private final legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal field_75390_d; // animal
    private final Class field_190857_e; // mateClass
    legacybridge.v1122.net.minecraft.world.World field_75394_a;
    private legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal field_75391_e; // targetMate
    int field_75392_b; // spawnBabyDelay
    double field_75393_c; // moveSpeed
    public EntityAIMate(legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal animal, double speed) { this(animal, speed, animal.getClass()); }
    public EntityAIMate(legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal animal, double speed, Class mateClass) {
        field_75390_d = animal; field_75394_a = animal.field_70170_p; field_190857_e = mateClass; field_75393_c = speed; func_75248_a(3);
    }
    @Override public boolean func_75250_a() {
        if (!field_75390_d.func_70880_s()) return false;
        field_75391_e = nearbyMate();
        return field_75391_e != null;
    }
    @Override public boolean func_75253_b() { return field_75391_e.func_70089_S() && field_75391_e.func_70880_s() && field_75392_b < 60; }
    @Override public void func_75251_c() { field_75391_e = null; field_75392_b = 0; }
    @Override public void func_75246_d() {
        field_75390_d.func_70671_ap().func_75651_a(field_75391_e, 10.0F, field_75390_d.func_70646_bf());
        field_75390_d.func_70661_as().func_75497_a(field_75391_e, field_75393_c);
        if (++field_75392_b >= 60 && field_75390_d.func_70068_e(field_75391_e) < 9.0D) func_75388_i();
    }
    private legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal nearbyMate() {
        legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal best = null;
        double bestSq = Double.MAX_VALUE;
        for (Object o : field_75394_a.func_72872_a(field_190857_e, field_75390_d.func_174813_aQ().func_186662_g(8.0D))) {
            var a = (legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal) o;
            if (field_75390_d.func_70878_b(a) && field_75390_d.func_70068_e(a) < bestSq) { best = a; bestSq = field_75390_d.func_70068_e(a); }
        }
        return best;
    }
    /** spawnBaby */
    protected void func_75388_i() {
        var event = new legacybridge.v1122.net.minecraftforge.event.entity.living.BabyEntitySpawnEvent(field_75390_d, field_75391_e, field_75390_d.func_90011_a(field_75391_e));
        if (legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(event)) { // cancelled: the parents still rest, as Forge
            field_75390_d.func_70873_a(6000); field_75391_e.func_70873_a(6000);
            field_75390_d.func_70875_t(); field_75391_e.func_70875_t();
            return;
        }
        var child = event.getChild();
        if (child == null) return;
        field_75390_d.func_70873_a(6000); field_75391_e.func_70873_a(6000);
        field_75390_d.func_70875_t(); field_75391_e.func_70875_t();
        child.func_70873_a(-24000);
        child.func_70012_b(field_75390_d.field_70165_t, field_75390_d.field_70163_u, field_75390_d.field_70161_v, 0.0F, 0.0F);
        field_75394_a.func_72838_d(child);
    }
}
