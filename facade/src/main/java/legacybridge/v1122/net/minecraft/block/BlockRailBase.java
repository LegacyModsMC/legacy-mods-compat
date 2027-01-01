package legacybridge.v1122.net.minecraft.block;

import legacybridge.v1122.net.minecraft.block.state.IBlockState;

// shortcut: not abstract (1.12.2 is) so VanillaContent can build vanilla slabs/rails from it; give it real subclasses if a mod needs isDouble()/rail shapes.
public class BlockRailBase extends Block {
    protected BlockRailBase() { super(legacybridge.v1122.net.minecraft.block.material.Material.field_151594_q); func_149711_c(0.7F); }
    public static boolean func_176562_d(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        return func_176563_d(p0.func_180495_p(p1)); // isRailBlock
    }
    public static boolean func_176563_d(IBlockState p0) {
        return p0.func_177230_c() instanceof BlockRailBase; // isRailBlock
    }
    /** isFullCube */
    public boolean func_149686_d(IBlockState p0) { return false; }
    /** isOpaqueCube */
    public boolean func_149662_c(IBlockState p0) { return false; }
}
