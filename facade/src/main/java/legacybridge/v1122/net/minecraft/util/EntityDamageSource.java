// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityDamageSource extends legacybridge.v1122.net.minecraft.util.DamageSource {
    protected legacybridge.v1122.net.minecraft.entity.Entity field_76386_o; // damageSourceEntity
    public EntityDamageSource(java.lang.String type, legacybridge.v1122.net.minecraft.entity.Entity source) { super(type); field_76386_o = source; }
    protected EntityDamageSource() {}
    @Override public legacybridge.v1122.net.minecraft.entity.Entity func_76346_g() { return field_76386_o; }
    // ---- added by tools/stubgen --merge
    private boolean thorns;
    /** setIsThornsDamage */
    public legacybridge.v1122.net.minecraft.util.EntityDamageSource func_180138_v() { thorns = true; return this; }
    /** getIsThornsDamage */
    public boolean func_180139_w() { return thorns; }
}
