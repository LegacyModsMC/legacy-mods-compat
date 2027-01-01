package legacybridge.v1122.net.minecraft.block;

public class BlockFire extends Block {
    protected BlockFire() {}
    /** setFireInfo: how readily fire spreads to the block, and how readily it burns away */
    public void func_180686_a(Block p0, int p1, int p2) { FIRE.put(p0, new int[] {p1, p2}); }
    private static final java.util.Map<Block, int[]> FIRE = new java.util.concurrent.ConcurrentHashMap<>();
    static int[] legacyBridgeFire(Block b) { return FIRE.getOrDefault(b, new int[2]); }
    /** isFullCube */
    public boolean func_149686_d(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
    /** isOpaqueCube */
    public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
}
