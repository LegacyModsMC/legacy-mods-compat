package legacybridge.facade;

import legacybridge.v1122.net.minecraft.world.chunk.ChunkPrimer;
import legacybridge.v1122.net.minecraft.world.gen.NoiseGeneratorOctaves;
import legacybridge.v1122.net.minecraft.world.gen.layer.GenLayer;
import legacybridge.v1122.net.minecraft.world.gen.layer.GenLayerSmooth;
import legacybridge.v1122.net.minecraft.world.gen.layer.GenLayerZoom;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class WorldGenApiTest {
    /** a base layer: cell value = parity of x+z */
    static class Base extends GenLayer {
        Base() { super(1L); }
        @Override public int[] func_75904_a(int x, int z, int w, int h) {
            int[] r = new int[w * h];
            for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) r[i + j * w] = ((x + i) + (z + j)) & 1;
            return r;
        }
    }

    @Test void primerOutOfRangeAndBoundsAreSafe() {
        ChunkPrimer p = new ChunkPrimer();
        assertNull(p.legacyBridgeState(1, 2, 3));
        p.func_177855_a(99, 0, 0, null); // ignored
        assertNull(p.legacyBridgeState(99, 0, 0));
        assertNull(p.legacyBridgeState(15, 255, 15));
    }

    @Test void noiseIsDeterministicPerSeedAndBounded() {
        double[] a = new NoiseGeneratorOctaves(new Random(7), 4).func_76304_a(null, 0, 0, 0, 5, 3, 5, 0.1, 0.1, 0.1);
        double[] b = new NoiseGeneratorOctaves(new Random(7), 4).func_76304_a(null, 0, 0, 0, 5, 3, 5, 0.1, 0.1, 0.1);
        double[] c = new NoiseGeneratorOctaves(new Random(8), 4).func_76304_a(null, 0, 0, 0, 5, 3, 5, 0.1, 0.1, 0.1);
        assertEquals(75, a.length);
        assertArrayEquals(a, b);
        assertFalse(java.util.Arrays.equals(a, c));
        for (double v : a) assertTrue(Math.abs(v) < 40, "v=" + v);
        assertSame(a, new NoiseGeneratorOctaves(new Random(7), 4).func_76304_a(a, 0, 0, 0, 5, 3, 5, 0.1, 0.1, 0.1));
    }

    @Test void zoomAndSmoothGiveRequestedSizeAndAreDeterministic() {
        GenLayer l = new GenLayerSmooth(3L, GenLayerZoom.func_75915_a(10L, new Base(), 2));
        l.func_75905_a(1234L);
        int[] a = l.func_75904_a(-5, 7, 13, 9);
        assertEquals(13 * 9, a.length);
        l.func_75905_a(1234L);
        assertArrayEquals(a, l.func_75904_a(-5, 7, 13, 9));
        for (int v : a) assertTrue(v == 0 || v == 1);
    }
}
