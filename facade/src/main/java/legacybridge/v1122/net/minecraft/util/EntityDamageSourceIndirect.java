package legacybridge.v1122.net.minecraft.util;

import legacybridge.v1122.net.minecraft.entity.Entity;

public class EntityDamageSourceIndirect extends EntityDamageSource {
    private final Entity field_76387_p; // indirectEntity (who threw or shot it)
    public EntityDamageSourceIndirect(String type, Entity direct, Entity indirect) { super(type, direct); field_76387_p = indirect; }
    protected EntityDamageSourceIndirect() { field_76387_p = null; }
    @Override public Entity func_76364_f() { return field_76386_o; }
    @Override public Entity func_76346_g() { return field_76387_p; }
}
