package legacybridge.facade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import legacybridge.v1122.net.minecraft.world.biome.Biome;
import legacybridge.v1122.net.minecraft.world.biome.BiomeCache;
import legacybridge.v1122.net.minecraft.world.biome.BiomeProvider;
import org.junit.jupiter.api.Test;

class BiomeCacheTest {
    @Test void itStaysSmallHoweverFarItIsAsked() throws Exception {
        int[] asked = {0};
        var cache = new BiomeCache(new BiomeProvider() {
            @Override public Biome[] func_76937_a(Biome[] out, int x, int z, int w, int h) { asked[0]++; return out; }
        });
        var first = cache.func_76839_e(0, 0);
        assertSame(first, cache.func_76839_e(15, 15)); // the same chunk: not asked again
        assertEquals(1, asked[0]);
        for (int i = 1; i < 5000; i++) cache.func_76839_e(i << 4, 0);
        assertEquals(5000, asked[0]);
        var blocks = BiomeCache.class.getDeclaredField("blocks");
        blocks.setAccessible(true);
        assertEquals(true, ((java.util.Map<?, ?>) blocks.get(cache)).size() <= 512);
    }
}
