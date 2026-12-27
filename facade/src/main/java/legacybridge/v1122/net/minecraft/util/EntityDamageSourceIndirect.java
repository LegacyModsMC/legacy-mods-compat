// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityDamageSourceIndirect extends legacybridge.v1122.net.minecraft.util.EntityDamageSource {
    private final legacybridge.v1122.net.minecraft.entity.Entity field_76387_p; // indirectEntity (who threw or shot it)
    public EntityDamageSourceIndirect(java.lang.String type, legacybridge.v1122.net.minecraft.entity.Entity direct, legacybridge.v1122.net.minecraft.entity.Entity indirect) { super(type, direct); field_76387_p = indirect; }
    protected EntityDamageSourceIndirect() { field_76387_p = null; }
    @Override public legacybridge.v1122.net.minecraft.entity.Entity func_76364_f() { return field_76386_o; }
    @Override public legacybridge.v1122.net.minecraft.entity.Entity func_76346_g() { return field_76387_p; }
}
