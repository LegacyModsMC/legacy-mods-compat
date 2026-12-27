package legacybridge.v1122.net.minecraftforge.event.world;

/** Forge 1.12.2 GetCollisionBoxesEvent: fired by World.getCollisionBoxes; mods edit the list (iChunUtil portals drop the wall's box so entities walk in). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GetCollisionBoxesEvent extends legacybridge.v1122.net.minecraftforge.event.world.WorldEvent {
    private final legacybridge.v1122.net.minecraft.entity.Entity entity;
    private final legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB aabb;
    private final java.util.List collisionBoxesList;
    public GetCollisionBoxesEvent(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.Entity entity, legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB aabb, java.util.List boxes) {
        super(world); this.entity = entity; this.aabb = aabb; this.collisionBoxesList = boxes;
    }
    protected GetCollisionBoxesEvent() { this(null, null, null, null); }
    public legacybridge.v1122.net.minecraft.entity.Entity getEntity() { return entity; }
    public legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB getAabb() { return aabb; }
    public java.util.List getCollisionBoxesList() { return collisionBoxesList; }
}
