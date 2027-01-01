package legacybridge.v1122.net.minecraftforge.event.entity.living;

import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;

public class LivingSpawnEvent extends LivingEvent {
    protected LivingSpawnEvent() {}
    protected LivingSpawnEvent(EntityLivingBase entity) { super(entity); }

    public static class SpecialSpawn extends LivingSpawnEvent {
        protected SpecialSpawn() {}
        public SpecialSpawn(EntityLivingBase entity) { super(entity); }
    }

    public static class AllowDespawn extends LivingSpawnEvent {
        public AllowDespawn(EntityLivingBase entity) { super(entity); }
    }
    public legacybridge.v1122.net.minecraft.world.World getWorld() { return getEntity().field_70170_p; }
    public float getX() { return (float) getEntity().field_70165_t; }
    public float getY() { return (float) getEntity().field_70163_u; }
    public float getZ() { return (float) getEntity().field_70161_v; }
    /** May this mob appear here? DENY no, ALLOW yes, DEFAULT its own getCanSpawnHere decides. */
    public static class CheckSpawn extends LivingSpawnEvent {
        private final boolean spawner;
        public CheckSpawn(EntityLivingBase entity, boolean spawner) { super(entity); this.spawner = spawner; }
        public boolean isSpawner() { return spawner; }
    }
}
