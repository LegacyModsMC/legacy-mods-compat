package legacybridge.v1122.net.minecraft.block;

import legacybridge.v1122.net.minecraft.block.state.IBlockState;

public abstract class BlockRedstoneDiode extends BlockHorizontal {
    protected BlockRedstoneDiode() {}
    /** isDiode: a repeater or comparator */
    public static boolean func_185546_B(IBlockState p0) {
        var name = p0.func_177230_c().getRegistryName();
        return name != null && name.func_110624_b().equals("minecraft") && (name.func_110623_a().endsWith("_repeater") || name.func_110623_a().endsWith("_comparator"));
    }
    /** isFullCube */
    public boolean func_149686_d(IBlockState p0) { return false; }
    /** isOpaqueCube */
    public boolean func_149662_c(IBlockState p0) { return false; }
}
