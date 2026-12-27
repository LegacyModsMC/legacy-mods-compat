// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class MultiPartEntityPart extends legacybridge.v1122.net.minecraft.entity.Entity {
    public legacybridge.v1122.net.minecraft.entity.IEntityMultiPart field_70259_a;
    public java.lang.String field_146032_b;
    /** A part passes the hit on to its owner. shortcut: only when legacy code hits the part; to the modern game the mob is one box */
    @Override public boolean func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource source, float damage) { return field_70259_a.func_70965_a(this, source, damage); }
    public boolean func_70028_i(legacybridge.v1122.net.minecraft.entity.Entity other) { return this == other || field_70259_a == other; } // isEntityEqual
    protected MultiPartEntityPart() {}
    // ---- added by tools/stubgen --merge
    public MultiPartEntityPart(legacybridge.v1122.net.minecraft.entity.IEntityMultiPart p0, java.lang.String p1, float p2, float p3) {
        field_70170_p = p0.func_82194_d(); // getWorld
        func_70105_a(p2, p3);
        field_70259_a = p0; field_146032_b = p1; // partName
    }
}
