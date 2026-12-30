// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockFire extends legacybridge.v1122.net.minecraft.block.Block {
    protected BlockFire() {}
    // ---- added by tools/stubgen --merge
    /** setFireInfo: how readily fire spreads to the block, and how readily it burns away */
    public void func_180686_a(legacybridge.v1122.net.minecraft.block.Block p0, int p1, int p2) { FIRE.put(p0, new int[] {p1, p2}); }
    private static final java.util.Map<legacybridge.v1122.net.minecraft.block.Block, int[]> FIRE = new java.util.concurrent.ConcurrentHashMap<>();
    static int[] legacyBridgeFire(legacybridge.v1122.net.minecraft.block.Block b) { return FIRE.getOrDefault(b, new int[2]); }
    /** isFullCube */
    public boolean func_149686_d(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
    /** isOpaqueCube */
    public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
}
