package legacybridge.v1122.net.minecraft.block;

public class BlockHopper extends BlockContainer {
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyDirection field_176430_a = legacybridge.v1122.net.minecraft.block.properties.PropertyDirection.func_177712_a("facing", f -> f != legacybridge.v1122.net.minecraft.util.EnumFacing.UP); // vanilla 1.12.2
    public BlockHopper() {}
    /** isFullCube */
    public boolean func_149686_d(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
    /** isOpaqueCube */
    public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
}
