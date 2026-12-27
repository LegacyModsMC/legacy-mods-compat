// Hand-written to 1.12.2 semantics (D21: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

/** Runs to a random nearby spot while it has a revenge target (was hit) or is burning. shortcut: a burning mob doesn't look for water */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIPanic extends EntityAIBase {
    protected final legacybridge.v1122.net.minecraft.entity.EntityCreature field_75267_a; // creature
    protected double field_75265_b; // speed
    protected double field_75266_c, field_75263_d, field_75264_e; // randPosX, Y, Z
    public EntityAIPanic(legacybridge.v1122.net.minecraft.entity.EntityCreature creature, double speed) { field_75267_a = creature; field_75265_b = speed; func_75248_a(1); }
    @Override public boolean func_75250_a() {
        if (field_75267_a.func_70643_av() == null && !field_75267_a.func_70027_ad()) return false;
        return func_190863_f();
    }
    /** findRandomPosition */
    protected boolean func_190863_f() {
        var v = RandomPositionGenerator.func_75463_a(field_75267_a, 5, 4);
        if (v == null) return false;
        field_75266_c = v.field_72450_a; field_75263_d = v.field_72448_b; field_75264_e = v.field_72449_c;
        return true;
    }
    @Override public void func_75249_e() { field_75267_a.func_70661_as().func_75492_a(field_75266_c, field_75263_d, field_75264_e, field_75265_b); }
    @Override public boolean func_75253_b() { return !field_75267_a.func_70661_as().func_75500_f(); }
}
