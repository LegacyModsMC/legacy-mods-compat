package legacybridge.facade;

import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AreaLoadedTest {
    /** A world where only chunks with x < 2 are loaded. */
    static class HalfLoaded extends World {
        @Override public boolean func_175667_e(BlockPos pos) { return pos.func_177958_n() >> 4 < 2; }
    }

    @Test
    void areaIsLoadedOnlyWhenEveryChunkItTouchesIs() {
        World w = new HalfLoaded();
        assertTrue(w.func_175707_a(new BlockPos(0, 64, 0), new BlockPos(31, 70, 40)), "chunks x 0..1");
        assertFalse(w.func_175707_a(new BlockPos(0, 64, 0), new BlockPos(32, 70, 0)), "reaches chunk x 2");
        assertFalse(w.func_175707_a(new BlockPos(40, 64, 0), new BlockPos(0, 64, 0)), "corners in either order");
    }
}
