package legacybridge.v1122.net.minecraft.util;

import legacybridge.v1122.net.minecraft.entity.Entity;

public class EntityDamageSource extends DamageSource {
    protected Entity field_76386_o; // damageSourceEntity
    public EntityDamageSource(String type, Entity source) { super(type); field_76386_o = source; }
    protected EntityDamageSource() {}
    @Override public Entity func_76346_g() { return field_76386_o; }
    private boolean thorns;
    /** setIsThornsDamage */
    public EntityDamageSource func_180138_v() { thorns = true; return this; }
    /** getIsThornsDamage */
    public boolean func_180139_w() { return thorns; }
}
