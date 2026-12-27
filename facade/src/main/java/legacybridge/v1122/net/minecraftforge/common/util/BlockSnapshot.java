package legacybridge.v1122.net.minecraftforge.common.util;

import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;

/** 1.12.2's BlockSnapshot: a block position and its state at one moment. shortcut: no tile entity NBT, flags are ignored (always 3). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockSnapshot {
    private final World world;
    private final BlockPos pos;
    private final IBlockState replaced;
    protected BlockSnapshot() { this(null, null, null); }
    public BlockSnapshot(World world, BlockPos pos, IBlockState state) { this.world = world; this.pos = pos; this.replaced = state; }
    public static BlockSnapshot getBlockSnapshot(World world, BlockPos pos) { return new BlockSnapshot(world, pos, world.func_180495_p(pos)); }
    public IBlockState getReplacedBlock() { return replaced; }
    public IBlockState getCurrentBlock() { return world.func_180495_p(pos); }
    public World getWorld() { return world; }
    public BlockPos getPos() { return pos; }
    public boolean restore(boolean force) { return restore(force, true); }
    public boolean restore(boolean force, boolean notifyNeighbors) {
        if (!force && world.func_180495_p(pos) == replaced) return false;
        world.func_180501_a(pos, replaced, 3);
        return true;
    }
}
