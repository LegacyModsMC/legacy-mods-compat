package legacybridge.v1122.net.minecraft.block;

/** 1.12.2's air: nothing to draw (OpenBlocks' canvas asks before copying a block's look). */
public class BlockAir extends Block {
    protected BlockAir() { super(legacybridge.v1122.net.minecraft.block.material.Material.field_151579_a); }
    /** getRenderType */
    @Override public legacybridge.v1122.net.minecraft.util.EnumBlockRenderType func_149645_b(legacybridge.v1122.net.minecraft.block.state.IBlockState s) { return legacybridge.v1122.net.minecraft.util.EnumBlockRenderType.INVISIBLE; }
}
