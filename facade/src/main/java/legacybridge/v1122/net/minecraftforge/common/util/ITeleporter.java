package legacybridge.v1122.net.minecraftforge.common.util;

/** Forge 1.12.2: puts an entity in place in the world it is moving to (finds or builds a portal there). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface ITeleporter {
    void placeEntity(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.Entity entity, float yaw);
    default boolean isVanilla() { return false; }
}
