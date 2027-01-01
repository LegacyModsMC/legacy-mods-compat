package legacybridge.v1122.net.minecraft.block;

import legacybridge.v1122.net.minecraft.block.state.IBlockState;

public class BlockCauldron extends Block {
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyInteger field_176591_a;
    public void func_176590_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, IBlockState p2, int p3) {
        p0.func_180501_a(p1, p2.func_177226_a(field_176591_a, Math.max(0, Math.min(3, p3))), 2); // setWaterLevel
    }
    public BlockCauldron() {}
    /** isFullCube */
    public boolean func_149686_d(IBlockState p0) { return false; }
    /** isOpaqueCube */
    public boolean func_149662_c(IBlockState p0) { return false; }
}
