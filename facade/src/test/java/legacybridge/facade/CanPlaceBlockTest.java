package legacybridge.facade;

import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.block.material.Material;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CanPlaceBlockTest {
    @Test
    void placeableOnlyWhereTheBlockThereIsReplaceable() {
        Block air = new Block(Material.field_151579_a), stone = new Block(Material.field_151576_e), foam = new Block(Material.field_151580_n);
        World w = new World() { // stone up to y 64, air above
            @Override public IBlockState func_180495_p(BlockPos p) { return (p.func_177956_o() > 64 ? air : stone).func_176223_P(); }
        };
        assertTrue(foam.func_176196_c(w, new BlockPos(0, 65, 0)), "into air");
        assertFalse(foam.func_176196_c(w, new BlockPos(0, 64, 0)), "into stone");
        assertTrue(foam.func_176198_a(w, new BlockPos(0, 65, 0), EnumFacing.DOWN), "on a side: same rule");
    }
}
