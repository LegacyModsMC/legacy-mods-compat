package legacybridge.v1122.net.minecraft.entity;

public class EntitySpawnPlacementRegistry {
    /** getPlacementForEntity: water mobs and guardians in water, all others on the ground */
    public static EntityLiving.SpawnPlacementType func_180109_a(Class type) {
        boolean water = type != null && (legacybridge.v1122.net.minecraft.entity.passive.EntityWaterMob.class.isAssignableFrom(type) || legacybridge.v1122.net.minecraft.entity.monster.EntityGuardian.class.isAssignableFrom(type));
        return water ? EntityLiving.SpawnPlacementType.IN_WATER : EntityLiving.SpawnPlacementType.ON_GROUND;
    }
    public EntitySpawnPlacementRegistry() {}
}
