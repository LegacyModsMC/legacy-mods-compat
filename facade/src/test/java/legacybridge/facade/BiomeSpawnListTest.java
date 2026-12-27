package legacybridge.facade;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;
import legacybridge.v1122.net.minecraft.world.biome.BridgedBiome;
import legacybridge.v1122.net.minecraft.entity.EnumCreatureType;
import legacybridge.v1122.net.minecraft.world.biome.Biome;
import org.junit.jupiter.api.Test;

/** Mods look at a biome's monster list before adding their own mobs (Thaumcraft's angry zombies), and at its number. */
class BiomeSpawnListTest {
    @Test void vanillaBiomesHaveMonstersWhere1122Did() {
        assertFalse(BridgedBiome.early("test:plains", Set.of("PLAINS"), new float[] {0.8F, 0.4F}).func_76747_a(EnumCreatureType.MONSTER).isEmpty());
        assertTrue(BridgedBiome.early("test:mushroom", Set.of("MUSHROOM"), new float[] {0.9F, 1F}).func_76747_a(EnumCreatureType.MONSTER).isEmpty());
    }

    @Test void modBiomeHasDefaultMobsAndANumberThatMapsBack() {
        Biome b = new Biome(new Biome.BiomeProperties("Test")) {};
        assertEquals(8, b.func_76747_a(EnumCreatureType.MONSTER).size());
        assertSame(b, Biome.func_185357_a(Biome.func_185362_a(b)));
        assertEquals(Biome.func_185362_a(b), Biome.func_185362_a(b));
        assertEquals(-1, Biome.func_185362_a(null));
    }
}
