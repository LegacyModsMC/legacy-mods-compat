// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.gen;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ChunkProviderServer implements legacybridge.v1122.net.minecraft.world.chunk.IChunkProvider {
    public legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator field_186029_c;
    /** id2ChunkMap (loadedChunks), read from the live world. shortcut: lookups only, going through it finds nothing */
    public final it.unimi.dsi.fastutil.longs.Long2ObjectMap field_73244_f = new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<Object>() {
        @Override public Object get(long key) { return func_186026_b((int) key, (int) (key >> 32)); }
        @Override public boolean containsKey(long key) { return get(key) != null; }
    };
    public ChunkProviderServer(legacybridge.v1122.net.minecraft.world.WorldServer p0, legacybridge.v1122.net.minecraft.world.chunk.storage.IChunkLoader p1, legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator p2) {
        legacybridge.facade.Stub.hit("ChunkProviderServer.<init>(Lnet/minecraft/world/WorldServer;Lnet/minecraft/world/chunk/storage/IChunkLoader;Lnet/minecraft/world/gen/IChunkGenerator;)V");
    }
    private legacybridge.v1122.net.minecraft.world.World world;
    /** The bridged server world's provider: chunk handles come from the world (BridgedWorld.func_72964_e). */
    public ChunkProviderServer(legacybridge.v1122.net.minecraft.world.WorldServer world) { this.world = world; }
    /** provideChunk: never null; reading a block of it loads it */
    public legacybridge.v1122.net.minecraft.world.chunk.Chunk func_186025_d(int x, int z) { return world == null ? null : world.func_72964_e(x, z); }
    /** getLoadedChunk: null when it isn't, and never loads it */
    public legacybridge.v1122.net.minecraft.world.chunk.Chunk func_186026_b(int x, int z) { return func_73149_a(x, z) ? world.func_72964_e(x, z) : null; }
    /** getLoadedChunks */
    public java.util.Collection func_189548_a() {
        java.util.List<Object> out = new java.util.ArrayList<>();
        if (world instanceof legacybridge.facade.world.BridgedWorld w)
            for (long c : w.access().loadedChunks()) out.add(world.func_72964_e((int) c, (int) (c >> 32)));
        return out;
    }
    public boolean func_186027_a(boolean p0) {
        legacybridge.facade.Stub.hit("ChunkProviderServer.func_186027_a(Z)Z");
        return false;
    }
    public void func_104112_b() {
        legacybridge.facade.Stub.hit("ChunkProviderServer.func_104112_b()V");
    }
    public boolean func_73156_b() {
        legacybridge.facade.Stub.hit("ChunkProviderServer.func_73156_b()Z");
        return false;
    }
    public java.lang.String func_73148_d() {
        legacybridge.facade.Stub.hit("ChunkProviderServer.func_73148_d()Ljava/lang/String;");
        return null;
    }
    public boolean func_73149_a(int x, int z) {
        return world != null && world.func_175667_e(new legacybridge.v1122.net.minecraft.util.math.BlockPos(x << 4, 0, z << 4)); // chunkExists
    }
    protected ChunkProviderServer() {}
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.world.chunk.storage.IChunkLoader field_73247_e;
    public legacybridge.v1122.net.minecraft.world.WorldServer field_73251_h;
    public void func_189549_a(legacybridge.v1122.net.minecraft.world.chunk.Chunk p0) {
        legacybridge.facade.Stub.hit("ChunkProviderServer.func_189549_a(Lnet/minecraft/world/chunk/Chunk;)V");
    }
    public void func_73240_a() {
        legacybridge.facade.Stub.hit("ChunkProviderServer.func_73240_a()V");
    }
    public legacybridge.v1122.net.minecraft.world.chunk.Chunk func_186028_c(int p0, int p1) {
        legacybridge.facade.Stub.hit("ChunkProviderServer.func_186028_c(II)Lnet/minecraft/world/chunk/Chunk;");
        return null;
    }
    public boolean func_73157_c() {
        legacybridge.facade.Stub.hit("ChunkProviderServer.func_73157_c()Z");
        return false;
    }
    public int func_73152_e() {
        legacybridge.facade.Stub.hit("ChunkProviderServer.func_73152_e()I");
        return 0;
    }
}
