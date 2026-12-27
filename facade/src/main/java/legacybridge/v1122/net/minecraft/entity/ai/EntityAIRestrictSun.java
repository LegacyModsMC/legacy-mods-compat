package legacybridge.v1122.net.minecraft.entity.ai;

/** By day the mob's paths keep out of the sun. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIRestrictSun extends legacybridge.v1122.net.minecraft.entity.ai.EntityAIBase {
    private final legacybridge.v1122.net.minecraft.entity.EntityCreature mob;
    public EntityAIRestrictSun(legacybridge.v1122.net.minecraft.entity.EntityCreature mob) { this.mob = mob; }
    @Override public boolean func_75250_a() { return mob.field_70170_p.func_72935_r() && mob.func_184582_a(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.HEAD).func_190926_b(); }
    @Override public void func_75249_e() { if (mob.func_70661_as() instanceof legacybridge.v1122.net.minecraft.pathfinding.PathNavigateGround g) g.func_179685_e(true); }
    @Override public void func_75251_c() { if (mob.func_70661_as() instanceof legacybridge.v1122.net.minecraft.pathfinding.PathNavigateGround g) g.func_179685_e(false); }
}
