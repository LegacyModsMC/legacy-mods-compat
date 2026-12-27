// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block.state.pattern;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockMatcher implements com.google.common.base.Predicate<legacybridge.v1122.net.minecraft.block.state.IBlockState> {
    private final legacybridge.v1122.net.minecraft.block.Block block;
    private BlockMatcher(legacybridge.v1122.net.minecraft.block.Block b) { block = b; }
    /** forBlock */
    public static BlockMatcher func_177642_a(legacybridge.v1122.net.minecraft.block.Block b) { return new BlockMatcher(b); }
    public boolean apply(legacybridge.v1122.net.minecraft.block.state.IBlockState s) { return s != null && s.func_177230_c() == block; }
    protected BlockMatcher() { this(null); }
}
