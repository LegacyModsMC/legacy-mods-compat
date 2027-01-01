package legacybridge.v1122.net.minecraftforge.event.entity;

import legacybridge.v1122.net.minecraft.entity.Entity;

public class EntityMountEvent extends EntityEvent {
    private Entity mounting, mounted;
    public Entity getEntityMounting() { return mounting; }
    public Entity getEntityBeingMounted() { return mounted; }
    public boolean isMounting() { return true; }
    protected EntityMountEvent() {}
    public EntityMountEvent(Entity mounting, Entity mounted) { super(mounting); this.mounting = mounting; this.mounted = mounted; }
}
