// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIWander extends legacybridge.v1122.net.minecraft.entity.ai.EntityAIBase {
    protected final legacybridge.v1122.net.minecraft.entity.EntityCreature field_75457_a;
    protected double field_75455_b, field_75456_c, field_75453_d, field_75454_e; // x, y, z, speed
    protected int field_179481_f; // executionChance
    public EntityAIWander(legacybridge.v1122.net.minecraft.entity.EntityCreature creature, double speed) { this(creature, speed, 120); }
    public EntityAIWander(legacybridge.v1122.net.minecraft.entity.EntityCreature creature, double speed, int chance) { field_75457_a = creature; field_75454_e = speed; field_179481_f = chance; func_75248_a(1); }
    protected EntityAIWander() { this(null, 1.0, 120); }
    @Override public boolean func_75250_a() {
        if (field_75457_a.func_70681_au().nextInt(field_179481_f) != 0) return false;
        var r = field_75457_a.func_70681_au();
        field_75455_b = field_75457_a.field_70165_t + r.nextInt(17) - 8; field_75456_c = field_75457_a.field_70163_u + r.nextInt(7) - 3; field_75453_d = field_75457_a.field_70161_v + r.nextInt(17) - 8;
        return true;
    }
    @Override public boolean func_75253_b() { return !field_75457_a.func_70661_as().func_75500_f(); }
    @Override public void func_75249_e() { field_75457_a.func_70661_as().func_75492_a(field_75455_b, field_75456_c, field_75453_d, field_75454_e); }
    // ---- added by tools/stubgen --merge
    public void func_179479_b(int p0) {
        field_179481_f = p0; // setExecutionChance
    }
}
