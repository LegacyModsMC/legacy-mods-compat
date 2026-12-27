// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.event.world;

/** Forge 1.12.2 ChunkDataEvent: a chunk's own NBT is read (Load) or about to be written (Save); mods keep per-chunk data in it. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ChunkDataEvent extends legacybridge.v1122.net.minecraftforge.event.world.ChunkEvent {
    private final legacybridge.v1122.net.minecraft.nbt.NBTTagCompound data;
    public ChunkDataEvent(legacybridge.v1122.net.minecraft.world.chunk.Chunk chunk, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound data) { super(chunk); this.data = data; }
    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound getData() { return data; }
    protected ChunkDataEvent() { this(null, null); }

    public static class Load extends legacybridge.v1122.net.minecraftforge.event.world.ChunkDataEvent {
        public Load(legacybridge.v1122.net.minecraft.world.chunk.Chunk chunk, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound data) { super(chunk, data); }
        protected Load() {}
    }

    public static class Save extends legacybridge.v1122.net.minecraftforge.event.world.ChunkDataEvent {
        public Save(legacybridge.v1122.net.minecraft.world.chunk.Chunk chunk, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound data) { super(chunk, data); }
        protected Save() {}
    }
}
