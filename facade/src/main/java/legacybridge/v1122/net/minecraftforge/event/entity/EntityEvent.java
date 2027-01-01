package legacybridge.v1122.net.minecraftforge.event.entity;

import legacybridge.v1122.net.minecraft.entity.Entity;

public class EntityEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private Entity entity;
    public Entity getEntity() { return entity; }
    protected EntityEvent() {}
    public static class EntityConstructing extends EntityEvent {
        protected EntityConstructing() {}
    }
    /** Forge 1.12.2: an entity moved into another chunk (Portal Gun keeps its flying shot's chunk loaded). */
    public static class EnteringChunk extends EntityEvent {
        private final int newChunkX, newChunkZ, oldChunkX, oldChunkZ;
        public EnteringChunk(Entity entity, int newChunkX, int newChunkZ, int oldChunkX, int oldChunkZ) {
            super(entity); this.newChunkX = newChunkX; this.newChunkZ = newChunkZ; this.oldChunkX = oldChunkX; this.oldChunkZ = oldChunkZ;
        }
        public int getNewChunkX() { return newChunkX; }
        public int getNewChunkZ() { return newChunkZ; }
        public int getOldChunkX() { return oldChunkX; }
        public int getOldChunkZ() { return oldChunkZ; }
    }
    public EntityEvent(Entity p0) { entity = p0; }
}
