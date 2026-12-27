// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.event.entity;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private legacybridge.v1122.net.minecraft.entity.Entity entity;
    public legacybridge.v1122.net.minecraft.entity.Entity getEntity() { return entity; }
    protected EntityEvent() {}
    // ---- added by tools/stubgen --merge
    public static class EntityConstructing extends legacybridge.v1122.net.minecraftforge.event.entity.EntityEvent {
        protected EntityConstructing() {}
    }
    /** Forge 1.12.2: an entity moved into another chunk (Portal Gun keeps its flying shot's chunk loaded). */
    public static class EnteringChunk extends legacybridge.v1122.net.minecraftforge.event.entity.EntityEvent {
        private final int newChunkX, newChunkZ, oldChunkX, oldChunkZ;
        public EnteringChunk(legacybridge.v1122.net.minecraft.entity.Entity entity, int newChunkX, int newChunkZ, int oldChunkX, int oldChunkZ) {
            super(entity); this.newChunkX = newChunkX; this.newChunkZ = newChunkZ; this.oldChunkX = oldChunkX; this.oldChunkZ = oldChunkZ;
        }
        public int getNewChunkX() { return newChunkX; }
        public int getNewChunkZ() { return newChunkZ; }
        public int getOldChunkX() { return oldChunkX; }
        public int getOldChunkZ() { return oldChunkZ; }
    }
    // ---- added by tools/stubgen --merge
    public EntityEvent(legacybridge.v1122.net.minecraft.entity.Entity p0) { entity = p0; }
}
