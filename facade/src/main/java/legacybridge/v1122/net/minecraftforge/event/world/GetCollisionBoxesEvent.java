package legacybridge.v1122.net.minecraftforge.event.world;

import java.util.List;
import legacybridge.v1122.net.minecraft.entity.Entity;
import legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB;

/** Forge 1.12.2 GetCollisionBoxesEvent: fired by World.getCollisionBoxes; mods edit the list (iChunUtil portals drop the wall's box so entities walk in). */
public class GetCollisionBoxesEvent extends WorldEvent {
    private final Entity entity;
    private final AxisAlignedBB aabb;
    private final List collisionBoxesList;
    public GetCollisionBoxesEvent(legacybridge.v1122.net.minecraft.world.World world, Entity entity, AxisAlignedBB aabb, List boxes) {
        super(world); this.entity = entity; this.aabb = aabb; this.collisionBoxesList = boxes;
    }
    protected GetCollisionBoxesEvent() { this(null, null, null, null); }
    public Entity getEntity() { return entity; }
    public AxisAlignedBB getAabb() { return aabb; }
    public List getCollisionBoxesList() { return collisionBoxesList; }
}
