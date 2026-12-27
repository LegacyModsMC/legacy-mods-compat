// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntitySpawnPlacementRegistry {
    /** getPlacementForEntity: water mobs and guardians in water, all others on the ground */
    public static legacybridge.v1122.net.minecraft.entity.EntityLiving.SpawnPlacementType func_180109_a(java.lang.Class type) {
        boolean water = type != null && (legacybridge.v1122.net.minecraft.entity.passive.EntityWaterMob.class.isAssignableFrom(type) || legacybridge.v1122.net.minecraft.entity.monster.EntityGuardian.class.isAssignableFrom(type));
        return water ? legacybridge.v1122.net.minecraft.entity.EntityLiving.SpawnPlacementType.IN_WATER : legacybridge.v1122.net.minecraft.entity.EntityLiving.SpawnPlacementType.ON_GROUND;
    }
    protected EntitySpawnPlacementRegistry() {}
}
