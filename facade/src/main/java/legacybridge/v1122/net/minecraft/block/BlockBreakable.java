package legacybridge.v1122.net.minecraft.block;

public class BlockBreakable extends Block {
    protected BlockBreakable() {}
    protected BlockBreakable(legacybridge.v1122.net.minecraft.block.material.Material m) { super(m); }
    /** (material, ignoreSimilarity) shortcut: ignoreSimilarity not kept (glass-like neighbour face culling) */
    protected BlockBreakable(legacybridge.v1122.net.minecraft.block.material.Material p0, boolean p1) { super(p0); }
    /** isOpaqueCube */
    public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
}
