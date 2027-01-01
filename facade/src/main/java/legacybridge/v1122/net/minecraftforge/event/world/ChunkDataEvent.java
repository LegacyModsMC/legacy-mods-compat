// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.event.world;

import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.world.chunk.Chunk;

/** Forge 1.12.2 ChunkDataEvent: a chunk's own NBT is read (Load) or about to be written (Save); mods keep per-chunk data in it. */
public class ChunkDataEvent extends ChunkEvent {
    private final NBTTagCompound data;
    public ChunkDataEvent(Chunk chunk, NBTTagCompound data) { super(chunk); this.data = data; }
    public NBTTagCompound getData() { return data; }
    protected ChunkDataEvent() { this(null, null); }

    public static class Load extends ChunkDataEvent {
        public Load(Chunk chunk, NBTTagCompound data) { super(chunk, data); }
        protected Load() {}
    }

    public static class Save extends ChunkDataEvent {
        public Save(Chunk chunk, NBTTagCompound data) { super(chunk, data); }
        protected Save() {}
    }
}
