package legacybridge.v1122.net.minecraft.block.state.pattern;

import legacybridge.v1122.net.minecraft.block.Block;

public class BlockMatcher implements com.google.common.base.Predicate<legacybridge.v1122.net.minecraft.block.state.IBlockState> {
    private final Block block;
    private BlockMatcher(Block b) { block = b; }
    /** forBlock */
    public static BlockMatcher func_177642_a(Block b) { return new BlockMatcher(b); }
    public boolean apply(legacybridge.v1122.net.minecraft.block.state.IBlockState s) { return s != null && s.func_177230_c() == block; }
    protected BlockMatcher() { this(null); }
}
