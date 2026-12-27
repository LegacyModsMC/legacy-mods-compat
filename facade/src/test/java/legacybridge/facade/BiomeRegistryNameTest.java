package legacybridge.facade;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraft.world.biome.Biome;
import legacybridge.v1122.net.minecraft.world.biome.BridgedBiome;
import org.junit.jupiter.api.Test;

/** Mods go through Biome.REGISTRY and read the biomes' 1.12.2 names (a mob spawner's settings). */
class BiomeRegistryNameTest {
    @Test void aVanillaBiomeIsListedUnderItsOldName() {
        var hills = BridgedBiome.early("minecraft:windswept_hills", Set.of("HILLS"), new float[] {0.2F, 0.3F});
        assertEquals("Extreme Hills", hills.func_185359_l());
        assertSame(hills, Biome.field_185377_q.func_82594_a(new ResourceLocation("minecraft:windswept_hills")));
        assertSame(hills, Biome.func_150568_d(Biome.func_185362_a(hills)));
        boolean listed = false;
        for (Object b : Biome.field_185377_q) listed |= b == hills;
        assertTrue(listed);
        assertTrue(hills.getClass().getName().contains("net.minecraft")); // how a mod tells vanilla's from others
    }

    @Test void aModBiomeKeepsItsOwnName() { assertEquals("My Moor", new Biome(new Biome.BiomeProperties("My Moor")) {}.func_185359_l()); }
}
