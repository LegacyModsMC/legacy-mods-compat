// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.gen.feature;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class WorldGenerator {
    private boolean doBlockNotify;
    public WorldGenerator(boolean notify) { doBlockNotify = notify; }
    /** generate: subclasses do the work */
    public boolean func_180709_b(legacybridge.v1122.net.minecraft.world.World p0, java.util.Random p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2) { return false; }
    /** setBlockAndNotifyAdequately */
    protected void func_175903_a(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.block.state.IBlockState state) { world.func_180501_a(pos, state, doBlockNotify ? 3 : 2); }
    protected WorldGenerator() {}
    // ---- added by tools/stubgen --merge
    public void func_175904_e() {
        // setDecorationDefaults: nothing at this level, as 1.12.2
    }
}
