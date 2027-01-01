package legacybridge.v1122.net.minecraft.world.gen;

import legacybridge.v1122.net.minecraft.world.WorldServer;

public class ChunkProviderServer implements legacybridge.v1122.net.minecraft.world.chunk.IChunkProvider {
    public IChunkGenerator field_186029_c;
    /** id2ChunkMap (loadedChunks), read from the live world. shortcut: lookups only, going through it finds nothing */
    public final it.unimi.dsi.fastutil.longs.Long2ObjectMap field_73244_f = new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<Object>() {
        @Override public Object get(long key) { return func_186026_b((int) key, (int) (key >> 32)); }
        @Override public boolean containsKey(long key) { return get(key) != null; }
    };
    public ChunkProviderServer(WorldServer p0, legacybridge.v1122.net.minecraft.world.chunk.storage.IChunkLoader p1, IChunkGenerator p2) {
        legacybridge.facade.Stub.hit("ChunkProviderServer.<init>(Lnet/minecraft/world/WorldServer;Lnet/minecraft/world/chunk/storage/IChunkLoader;Lnet/minecraft/world/gen/IChunkGenerator;)V");
    }
    private legacybridge.v1122.net.minecraft.world.World world;
    /** The bridged server world's provider: chunk handles come from the world (BridgedWorld.func_72964_e). */
    public ChunkProviderServer(WorldServer world) { this.world = world; }
    /** provideChunk: never null. In a mod's dimension it is made and populated first, elsewhere reading a block of it loads it */
    public legacybridge.v1122.net.minecraft.world.chunk.Chunk func_186025_d(int x, int z) {
        if (world instanceof legacybridge.facade.world.BridgedWorld w && w.access() != null) w.access().provideChunk(x, z);
        return world == null ? null : world.func_72964_e(x, z);
    }
    /** isChunkGeneratedAt. shortcut: loaded ones only, a saved one that isn't loaded reads as not generated */
    public boolean func_191062_e(int x, int z) { return func_73149_a(x, z); }
    /** getLoadedChunk: null when it isn't, and never loads it */
    public legacybridge.v1122.net.minecraft.world.chunk.Chunk func_186026_b(int x, int z) { return func_73149_a(x, z) ? world.func_72964_e(x, z) : null; }
    /** getLoadedChunks */
    public java.util.Collection func_189548_a() {
        java.util.List<Object> out = new java.util.ArrayList<>();
        if (world instanceof legacybridge.facade.world.BridgedWorld w)
            for (long c : w.access().loadedChunks()) out.add(world.func_72964_e((int) c, (int) (c >> 32)));
        return out;
    }
    public boolean func_73149_a(int x, int z) {
        return world != null && world.func_175667_e(new legacybridge.v1122.net.minecraft.util.math.BlockPos(x << 4, 0, z << 4)); // chunkExists
    }
    protected ChunkProviderServer() {}
    public legacybridge.v1122.net.minecraft.world.chunk.storage.IChunkLoader field_73247_e;
    public WorldServer field_73251_h;
}
