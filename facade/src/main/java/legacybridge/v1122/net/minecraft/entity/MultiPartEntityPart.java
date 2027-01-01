package legacybridge.v1122.net.minecraft.entity;

public class MultiPartEntityPart extends Entity {
    public IEntityMultiPart field_70259_a;
    public String field_146032_b;
    /** A part passes the hit on to its owner. shortcut: only when legacy code hits the part; to the modern game the mob is one box */
    @Override public boolean func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource source, float damage) { return field_70259_a.func_70965_a(this, source, damage); }
    public boolean func_70028_i(Entity other) { return this == other || field_70259_a == other; } // isEntityEqual
    protected MultiPartEntityPart() {}
    public MultiPartEntityPart(IEntityMultiPart p0, String p1, float p2, float p3) {
        field_70170_p = p0.func_82194_d(); // getWorld
        func_70105_a(p2, p3);
        field_70259_a = p0; field_146032_b = p1; // partName
    }
}
