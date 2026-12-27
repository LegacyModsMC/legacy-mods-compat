// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.event.entity.living;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LivingSpawnEvent extends legacybridge.v1122.net.minecraftforge.event.entity.living.LivingEvent {
    protected LivingSpawnEvent() {}
    protected LivingSpawnEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity) { super(entity); }

    public static class SpecialSpawn extends legacybridge.v1122.net.minecraftforge.event.entity.living.LivingSpawnEvent {
        protected SpecialSpawn() {}
        public SpecialSpawn(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity) { super(entity); }
    }

    public static class AllowDespawn extends legacybridge.v1122.net.minecraftforge.event.entity.living.LivingSpawnEvent {
        public AllowDespawn(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity) { super(entity); }
    }
    public legacybridge.v1122.net.minecraft.world.World getWorld() { return getEntity().field_70170_p; }
    public float getX() { return (float) getEntity().field_70165_t; }
    public float getY() { return (float) getEntity().field_70163_u; }
    public float getZ() { return (float) getEntity().field_70161_v; }
    /** May this mob appear here? DENY no, ALLOW yes, DEFAULT its own getCanSpawnHere decides. */
    public static class CheckSpawn extends LivingSpawnEvent {
        private final boolean spawner;
        public CheckSpawn(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, boolean spawner) { super(entity); this.spawner = spawner; }
        public boolean isSpawner() { return spawner; }
    }
}
