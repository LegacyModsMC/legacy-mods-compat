package legacybridge.facade;

import legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AxisAlignedBBTest {
    @Test
    void behavesLike1122() {
        var box = new AxisAlignedBB(1, 1, 1, 0, 0, 0); // corners in any order
        assertEquals(new AxisAlignedBB(0, 0, 0, 1, 1, 1), box);
        assertEquals(new AxisAlignedBB(3, 4, 5, 4, 5, 6), box.func_186670_a(new BlockPos(3, 4, 5)));   // offset
        assertEquals(new AxisAlignedBB(-1, -1, -1, 2, 2, 2), box.func_186662_g(1));                    // grow
        assertEquals(new AxisAlignedBB(0, -2, 0, 1, 1, 1), box.func_72321_a(0, -2, 0));                // expand
        assertEquals(new AxisAlignedBB(0, 0, 0, 3, 1, 1), box.func_111270_a(new AxisAlignedBB(2, 0, 0, 3, 1, 1))); // union
        assertTrue(box.func_72326_a(new AxisAlignedBB(0.5, 0.5, 0.5, 2, 2, 2)));
        assertFalse(box.func_72326_a(new AxisAlignedBB(1, 0, 0, 2, 1, 1))); // touching faces don't intersect
    }
}
