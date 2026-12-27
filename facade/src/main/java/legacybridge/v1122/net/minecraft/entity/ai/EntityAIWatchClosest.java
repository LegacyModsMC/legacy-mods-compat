// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21/K26: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIWatchClosest extends EntityAIBase {
    protected legacybridge.v1122.net.minecraft.entity.EntityLiving field_75332_b; // entity
    protected legacybridge.v1122.net.minecraft.entity.Entity field_75334_a; // closestEntity
    protected float field_75333_c; // maxDistanceForPlayer
    private int lookTime;
    protected float field_75331_e = 0.02F; // chance
    protected Class field_75329_f; // watchedClass
    public EntityAIWatchClosest(legacybridge.v1122.net.minecraft.entity.EntityLiving entity, Class watched, float maxDist) { field_75332_b = entity; field_75329_f = watched; field_75333_c = maxDist; func_75248_a(2); }
    public EntityAIWatchClosest(legacybridge.v1122.net.minecraft.entity.EntityLiving entity, Class watched, float maxDist, float chance) { this(entity, watched, maxDist); field_75331_e = chance; }
    protected EntityAIWatchClosest() {}
    @Override public boolean func_75250_a() {
        if (field_75332_b.func_70681_au().nextFloat() >= field_75331_e) return false;
        if (field_75332_b.func_70638_az() != null) field_75334_a = field_75332_b.func_70638_az();
        else {
            field_75334_a = null;
            double best = Double.MAX_VALUE;
            for (Object o : field_75332_b.field_70170_p.func_72872_a(field_75329_f, field_75332_b.func_174813_aQ().func_72314_b(field_75333_c, 3D, field_75333_c))) {
                var e = (legacybridge.v1122.net.minecraft.entity.Entity) o;
                double d = field_75332_b.func_70068_e(e);
                if (e != field_75332_b && d < best) { best = d; field_75334_a = e; }
            }
        }
        return field_75334_a != null;
    }
    @Override public boolean func_75253_b() { return field_75334_a.func_70089_S() && field_75332_b.func_70068_e(field_75334_a) <= (double) (field_75333_c * field_75333_c) && lookTime > 0; }
    @Override public void func_75249_e() { lookTime = 40 + field_75332_b.func_70681_au().nextInt(40); }
    @Override public void func_75251_c() { field_75334_a = null; }
    @Override public void func_75246_d() { field_75332_b.func_70671_ap().func_75650_a(field_75334_a.field_70165_t, field_75334_a.field_70163_u + field_75334_a.func_70047_e(), field_75334_a.field_70161_v, 10F, field_75332_b.func_70646_bf()); --lookTime; }
}
