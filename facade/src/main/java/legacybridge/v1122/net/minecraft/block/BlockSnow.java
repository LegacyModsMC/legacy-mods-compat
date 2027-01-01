package legacybridge.v1122.net.minecraft.block;

public class BlockSnow extends Block {
    public static final legacybridge.v1122.net.minecraft.block.properties.PropertyInteger field_176315_a = legacybridge.v1122.net.minecraft.block.properties.PropertyInteger.func_177719_a("layers", 1, 8);
    protected BlockSnow() {}
    /** isFullCube */
    public boolean func_149686_d(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return ((Integer) p0.func_177229_b(field_176315_a)) == 8; }
    /** isOpaqueCube */
    public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
}
