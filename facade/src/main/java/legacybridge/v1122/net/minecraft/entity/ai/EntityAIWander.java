// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIWander extends legacybridge.v1122.net.minecraft.entity.ai.EntityAIBase {
    protected final legacybridge.v1122.net.minecraft.entity.EntityCreature field_75457_a;
    protected double field_75455_b, field_75456_c, field_75453_d, field_75454_e; // x, y, z, speed
    protected int field_179481_f; // executionChance
    protected boolean field_179482_g; // mustUpdate
    public EntityAIWander(legacybridge.v1122.net.minecraft.entity.EntityCreature creature, double speed) { this(creature, speed, 120); }
    public EntityAIWander(legacybridge.v1122.net.minecraft.entity.EntityCreature creature, double speed, int chance) { field_75457_a = creature; field_75454_e = speed; field_179481_f = chance; func_75248_a(1); }
    protected EntityAIWander() { this(null, 1.0, 120); }
    @Override public boolean func_75250_a() {
        if (!field_179482_g && field_75457_a.func_70681_au().nextInt(field_179481_f) != 0) return false;
        var to = func_190864_f();
        if (to == null) return false;
        field_75455_b = to.field_72450_a; field_75456_c = to.field_72448_b; field_75453_d = to.field_72449_c;
        field_179482_g = false;
        return true;
    }
    /** getPosition: where to */
    protected legacybridge.v1122.net.minecraft.util.math.Vec3d func_190864_f() { return RandomPositionGenerator.func_75463_a(field_75457_a, 10, 7); }
    /** makeUpdate: set off now, whatever the chance */
    public void func_179480_f() { field_179482_g = true; }
    @Override public boolean func_75253_b() { return !field_75457_a.func_70661_as().func_75500_f(); }
    @Override public void func_75249_e() { field_75457_a.func_70661_as().func_75492_a(field_75455_b, field_75456_c, field_75453_d, field_75454_e); }
    // ---- added by tools/stubgen --merge
    public void func_179479_b(int p0) {
        field_179481_f = p0; // setExecutionChance
    }
}
