package legacybridge.v1122.net.minecraft.world.biome;

/** Caches the 16x16 biome block of each chunk column from the provider's getBiomesForGeneration. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BiomeCache {
    private final legacybridge.v1122.net.minecraft.world.biome.BiomeProvider provider;
    private final java.util.Map<Long, legacybridge.v1122.net.minecraft.world.biome.Biome[]> blocks = new java.util.HashMap<>();
    public BiomeCache(legacybridge.v1122.net.minecraft.world.biome.BiomeProvider provider) { this.provider = provider; }
    /** getBiome(x, z, default) in block coordinates */
    public legacybridge.v1122.net.minecraft.world.biome.Biome func_180284_a(int x, int z, legacybridge.v1122.net.minecraft.world.biome.Biome def) {
        legacybridge.v1122.net.minecraft.world.biome.Biome b = func_76839_e(x, z)[(x & 15) | (z & 15) << 4];
        return b != null ? b : def;
    }
    /** cleanupCache */
    public void func_76838_a() { if (blocks.size() >= 512) blocks.clear(); }
    /** getCachedBiomes: the 256 biomes of the chunk column containing block x,z */
    public legacybridge.v1122.net.minecraft.world.biome.Biome[] func_76839_e(int x, int z) {
        long key = (long) (x >> 4) & 0xffffffffL | (long) (z >> 4) << 32;
        legacybridge.v1122.net.minecraft.world.biome.Biome[] b = blocks.get(key);
        if (b != null) return b;
        func_76838_a(); // 1.12.2 tidied it from the world's tick
        blocks.put(key, b = provider.func_76937_a(new legacybridge.v1122.net.minecraft.world.biome.Biome[256], x >> 4 << 4, z >> 4 << 4, 16, 16));
        return b;
    }
    protected BiomeCache() { provider = null; }
}
