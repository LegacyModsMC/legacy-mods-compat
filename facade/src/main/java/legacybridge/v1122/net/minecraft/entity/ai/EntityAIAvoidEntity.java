// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21/K26: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIAvoidEntity extends EntityAIBase {
    private final legacybridge.v1122.net.minecraft.entity.EntityCreature entity;
    private final double farSpeed, nearSpeed;
    private final float avoidDistance;
    private final Class classToAvoid;
    private legacybridge.v1122.net.minecraft.entity.Entity closest;
    private double tx, ty, tz;
    public EntityAIAvoidEntity(legacybridge.v1122.net.minecraft.entity.EntityCreature entity, Class avoid, float dist, double farSpeed, double nearSpeed) { this.entity = entity; classToAvoid = avoid; avoidDistance = dist; this.farSpeed = farSpeed; this.nearSpeed = nearSpeed; func_75248_a(1); }
    protected EntityAIAvoidEntity() { this(null, null, 0F, 1D, 1D); }
    @Override public boolean func_75250_a() {
        closest = null;
        double best = Double.MAX_VALUE;
        for (Object o : entity.field_70170_p.func_72872_a(classToAvoid, entity.func_174813_aQ().func_72314_b(avoidDistance, 3D, avoidDistance))) {
            var e = (legacybridge.v1122.net.minecraft.entity.Entity) o;
            double d = entity.func_70068_e(e);
            if (e != entity && e.func_70089_S() && d < best) { best = d; closest = e; }
        }
        if (closest == null) return false;
        // shortcut: flee 8 blocks straight away from it (1.12.2 searches random points and checks the path)
        double dx = entity.field_70165_t - closest.field_70165_t, dz = entity.field_70161_v - closest.field_70161_v, f = Math.max(Math.sqrt(dx * dx + dz * dz), 1.0E-3D);
        tx = entity.field_70165_t + dx / f * 8D; ty = entity.field_70163_u; tz = entity.field_70161_v + dz / f * 8D;
        return true;
    }
    @Override public boolean func_75253_b() { return !entity.func_70661_as().func_75500_f(); }
    @Override public void func_75249_e() { entity.func_70661_as().func_75492_a(tx, ty, tz, farSpeed); }
    @Override public void func_75251_c() { closest = null; }
    @Override public void func_75246_d() { entity.func_70661_as().func_75489_a(entity.func_70068_e(closest) < 49D ? nearSpeed : farSpeed); }
}
