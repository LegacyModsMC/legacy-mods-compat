package legacybridge.backend;

import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.world.storage.WorldSavedData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.event.level.ChunkDataEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;

/**
 * Forge's ChunkDataEvent.Load/Save (K24). 1.12.2 mods keep per-chunk data (Thaumcraft's aura) in a chunk-sized NBT;
 * modern chunk data is immutable once serialized, so the bridge keeps each chunk's legacy NBT in the dimension's
 * legacy saved data, one file per 32x32-chunk region ("legacybridge_chunkdata_<rx>_<rz>", key "x,z"; a single file passed the
 * game's 2 MB read limit in a well-explored world and was then re-read, and failed, for every chunk), written when the world saves. Load fires for chunks read
 * from disk, with an empty tag if the mod never saved one (as 1.12.2 for an older chunk); new chunks get no event.
 */
public final class LegacyChunkData extends WorldSavedData {
    static final String NAME = "legacybridge_chunkdata";
    private final NBTTagCompound chunks = new NBTTagCompound();

    public LegacyChunkData(String name) { super(name); }

    @Override public void func_76184_a(NBTTagCompound nbt) { for (String k : nbt.func_150296_c()) chunks.func_74782_a(k, nbt.func_74781_a(k)); }
    @Override public NBTTagCompound func_189551_b(NBTTagCompound nbt) { for (String k : chunks.func_150296_c()) nbt.func_74782_a(k, chunks.func_74781_a(k)); return nbt; }

    private static LegacyChunkData of(legacybridge.v1122.net.minecraft.world.World w, int cx, int cz) {
        var store = w.getPerWorldStorage();
        String name = NAME + "_" + (cx >> 5) + "_" + (cz >> 5);
        var d = (LegacyChunkData) store.func_75742_a(LegacyChunkData.class, name);
        if (d == null) { d = new LegacyChunkData(name); store.func_75745_a(name, d); }
        return d;
    }

    /** The chunk is about to be written: the mods fill a fresh tag, kept when they added anything. */
    static void onSave(ChunkDataEvent.Save e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !(e.getChunk() instanceof LevelChunk chunk)) return;
        var world = LegacyWorlds.get(level);
        var lc = world.func_72964_e(chunk.getPos().x(), chunk.getPos().z());
        var tag = new NBTTagCompound();
        legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.world.ChunkDataEvent.Save(lc, tag));
        var d = of(world, chunk.getPos().x(), chunk.getPos().z());
        String key = chunk.getPos().x() + "," + chunk.getPos().z();
        if (tag.func_82582_d()) { if (d.chunks.func_74764_b(key)) { d.chunks.func_82580_o(key); d.func_76185_a(); } }
        else { d.chunks.func_74782_a(key, tag); d.func_76185_a(); }
    }

    /** A chunk read from disk has joined the level (main thread). */
    static void onLoad(ChunkEvent.Load e) {
        if (e.isNewChunk() || !(e.getLevel() instanceof ServerLevel level) || !(e.getChunk() instanceof LevelChunk chunk)) return;
        var world = LegacyWorlds.get(level);
        var lc = world.func_72964_e(chunk.getPos().x(), chunk.getPos().z());
        var tag = of(world, chunk.getPos().x(), chunk.getPos().z()).chunks.func_74775_l(chunk.getPos().x() + "," + chunk.getPos().z()); // empty when nothing was saved
        legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.world.ChunkDataEvent.Load(lc, tag));
    }
}
