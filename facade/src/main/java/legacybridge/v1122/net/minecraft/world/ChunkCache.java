package legacybridge.v1122.net.minecraft.world;

import legacybridge.v1122.net.minecraft.util.math.BlockPos;

public class ChunkCache implements IBlockAccess {
    // 1.12.2: a snapshot of a region for reading off-thread. shortcut: reads the live world (the bridge's legacy code runs on the game threads); a real copy if a mod reads it from its own thread
    protected World field_72815_e; // world
    public ChunkCache(World world, BlockPos from, BlockPos to, int extra) { field_72815_e = world; }
    @Override public legacybridge.v1122.net.minecraft.tileentity.TileEntity func_175625_s(BlockPos pos) { return field_72815_e.func_175625_s(pos); }
    @Override public legacybridge.v1122.net.minecraft.block.state.IBlockState func_180495_p(BlockPos pos) { return field_72815_e.func_180495_p(pos); }
    @Override public int func_175626_b(BlockPos pos, int minLight) { return field_72815_e.func_175626_b(pos, minLight); }
    @Override public boolean func_175623_d(BlockPos pos) { return field_72815_e.func_175623_d(pos); }
    @Override public legacybridge.v1122.net.minecraft.world.biome.Biome func_180494_b(BlockPos pos) { return field_72815_e.func_180494_b(pos); }
    @Override public int func_175627_a(BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing side) { return field_72815_e.func_175627_a(pos, side); }
    @Override public WorldType func_175624_G() { return field_72815_e.func_175624_G(); }
    @Override public boolean isSideSolid(BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing side, boolean ifAir) { return field_72815_e.isSideSolid(pos, side, ifAir); }
    protected ChunkCache() {}
}
