// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.event.world;

import legacybridge.v1122.net.minecraft.world.chunk.Chunk;

/** Forge 1.12.2 ChunkEvent: an event about one chunk (a handle: blocks go through the world). */
public class ChunkEvent extends WorldEvent {
    private final Chunk chunk;
    public ChunkEvent(Chunk chunk) { super(chunk == null ? null : chunk.func_177412_p()); this.chunk = chunk; }
    public Chunk getChunk() { return chunk; }
    protected ChunkEvent() { this(null); }

    public static class Load extends ChunkEvent {
        public Load(Chunk chunk) { super(chunk); }
        protected Load() {}
    }

    public static class Unload extends ChunkEvent {
        public Unload(Chunk chunk) { super(chunk); }
        protected Unload() {}
    }
}
