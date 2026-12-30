package legacybridge.facade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import legacybridge.v1122.net.minecraft.world.gen.layer.GenLayer;
import org.junit.jupiter.api.Test;

/** 1.12.2's selectModeOrRandom: the value most of the four share wins, else one of them. */
class LayerPickTest {
    static class Probe extends GenLayer {
        Probe() { super(1L); func_75905_a(5L); func_75903_a(0, 0); }
        int mode(int a, int b, int c, int d) { return func_151617_b(a, b, c, d); }
    }

    @Test
    void mostSharedValueWins() {
        var p = new Probe();
        assertEquals(3, p.mode(3, 3, 3, 9));
        assertEquals(3, p.mode(9, 3, 3, 7));
        for (int i = 0; i < 20; i++) assertTrue(p.mode(1, 1, 2, 2) <= 2);
    }
}
