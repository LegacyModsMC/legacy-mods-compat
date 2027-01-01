package legacybridge.backend;

import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyChunkEffectsTest {
    /** The walk meets every chunk of a square around the spawn exactly once, ring by ring. */
    @Test void spiralCoversTheSquare() {
        var seen = new HashSet<Long>();
        int[] w = {0, 0, 0, -1};
        for (int i = 0; i < 21 * 21; i++) {
            assertEquals(0, Math.max(Math.abs(w[0]), Math.abs(w[1])) / 11, "outside the square at " + i);
            seen.add((long) w[0] << 32 ^ w[1] & 0xFFFFFFFFL);
            LegacyChunkEffects.next(w);
        }
        assertEquals(21 * 21, seen.size());
    }
}
