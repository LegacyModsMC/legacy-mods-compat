package legacybridge.v1122.net.minecraft.block.state;

/** 1.12.2 BlockWorldState: a world position whose block state is read on first ask (only if loaded, unless forceLoad). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockWorldState {
    private final legacybridge.v1122.net.minecraft.world.World world;
    private final legacybridge.v1122.net.minecraft.util.math.BlockPos pos;
    private final boolean forceLoad;
    private IBlockState state;
    public BlockWorldState(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, boolean forceLoad) { this.world = world; this.pos = pos; this.forceLoad = forceLoad; }
    /** getBlockState */
    public IBlockState func_177509_a() {
        if (state == null && (forceLoad || world.func_175667_e(pos))) state = world.func_180495_p(pos);
        return state;
    }
    /** getPos */
    public legacybridge.v1122.net.minecraft.util.math.BlockPos func_177508_d() { return pos; }
    protected BlockWorldState() { world = null; pos = null; forceLoad = false; }
}
