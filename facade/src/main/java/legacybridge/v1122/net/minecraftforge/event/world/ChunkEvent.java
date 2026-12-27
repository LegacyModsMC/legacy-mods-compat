// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.event.world;

/** Forge 1.12.2 ChunkEvent: an event about one chunk (a handle: blocks go through the world). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ChunkEvent extends legacybridge.v1122.net.minecraftforge.event.world.WorldEvent {
    private final legacybridge.v1122.net.minecraft.world.chunk.Chunk chunk;
    public ChunkEvent(legacybridge.v1122.net.minecraft.world.chunk.Chunk chunk) { super(chunk == null ? null : chunk.func_177412_p()); this.chunk = chunk; }
    public legacybridge.v1122.net.minecraft.world.chunk.Chunk getChunk() { return chunk; }
    protected ChunkEvent() { this(null); }

    public static class Load extends legacybridge.v1122.net.minecraftforge.event.world.ChunkEvent {
        public Load(legacybridge.v1122.net.minecraft.world.chunk.Chunk chunk) { super(chunk); }
        protected Load() {}
    }

    public static class Unload extends legacybridge.v1122.net.minecraftforge.event.world.ChunkEvent {
        public Unload(legacybridge.v1122.net.minecraft.world.chunk.Chunk chunk) { super(chunk); }
        protected Unload() {}
    }
}
