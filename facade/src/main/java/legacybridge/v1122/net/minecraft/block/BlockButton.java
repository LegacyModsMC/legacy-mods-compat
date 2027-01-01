package legacybridge.v1122.net.minecraft.block;

public abstract class BlockButton extends BlockDirectional {
    /** POWERED */
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyBool field_176584_b = legacybridge.v1122.net.minecraft.block.properties.PropertyBool.func_177716_a("powered");
    protected BlockButton() {}
    /** isFullCube */
    public boolean func_149686_d(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
    /** isOpaqueCube */
    public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
}
