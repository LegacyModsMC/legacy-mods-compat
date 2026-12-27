package legacybridge.facade;

import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;
import legacybridge.v1122.net.minecraft.world.biome.Biome;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CelestialAngleTest {
    /** A world at a fixed point of the day (0 = noon, 0.5 = midnight), with one biome everywhere. */
    static class At extends World {
        final float angle; final Biome biome = new Biome() {};
        At(float angle) { this.angle = angle; }
        @Override public float func_72826_c(float partialTicks) { return angle; }
        @Override public Biome func_180494_b(BlockPos pos) { return biome; }
    }

    @Test
    void radiansAreTheDayFractionTimesTwoPi() {
        // solar code (IC2's solar generator, CompactSolars) takes cos of this: bright at noon, dark at midnight
        assertEquals(1.0, Math.cos(new At(0F).func_72929_e(1F)), 1e-6);
        assertEquals(-1.0, Math.cos(new At(0.5F).func_72929_e(1F)), 1e-6);
    }

    @Test
    void chunkBiomeIsTheWorlds() {
        At w = new At(0F);
        var chunk = new legacybridge.v1122.net.minecraft.world.chunk.Chunk(w, 0, 0);
        assertSame(w.biome, chunk.func_177411_a(new BlockPos(1, 64, 1), null));
    }
}
