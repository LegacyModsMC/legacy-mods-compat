package legacybridge.v1122.net.minecraft.block.state;

import legacybridge.v1122.net.minecraft.util.math.BlockPos;

/** 1.12.2 BlockWorldState: a world position whose block state is read on first ask (only if loaded, unless forceLoad). */
public class BlockWorldState {
    private final legacybridge.v1122.net.minecraft.world.World world;
    private final BlockPos pos;
    private final boolean forceLoad;
    private IBlockState state;
    public BlockWorldState(legacybridge.v1122.net.minecraft.world.World world, BlockPos pos, boolean forceLoad) { this.world = world; this.pos = pos; this.forceLoad = forceLoad; }
    /** getBlockState */
    public IBlockState func_177509_a() {
        if (state == null && (forceLoad || world.func_175667_e(pos))) state = world.func_180495_p(pos);
        return state;
    }
    /** getPos */
    public BlockPos func_177508_d() { return pos; }
    protected BlockWorldState() { world = null; pos = null; forceLoad = false; }
}
