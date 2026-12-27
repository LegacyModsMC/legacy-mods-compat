package legacybridge.facade;

import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.init.Blocks;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlockIdTest {
    @Test
    void idsRoundTripAndUnknownIsAir() {
        int stone = Block.func_149682_b(Blocks.field_150348_b);
        assertTrue(stone >= 0);
        assertSame(Blocks.field_150348_b, Block.func_149729_e(stone));
        assertSame(Blocks.field_150350_a, Block.func_149729_e(999_999));
        var granite = Blocks.field_150348_b.func_176203_a(1);
        assertSame(granite, Block.func_176220_d(Block.func_176210_f(granite)));
    }
}
