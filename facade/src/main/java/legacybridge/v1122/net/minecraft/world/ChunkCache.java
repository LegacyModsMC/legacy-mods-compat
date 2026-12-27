// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ChunkCache implements legacybridge.v1122.net.minecraft.world.IBlockAccess {
    // 1.12.2: a snapshot of a region for reading off-thread. shortcut: reads the live world (the bridge's legacy code runs on the game threads); a real copy if a mod reads it from its own thread
    protected legacybridge.v1122.net.minecraft.world.World field_72815_e; // world
    public ChunkCache(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos from, legacybridge.v1122.net.minecraft.util.math.BlockPos to, int extra) { field_72815_e = world; }
    @Override public legacybridge.v1122.net.minecraft.tileentity.TileEntity func_175625_s(legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return field_72815_e.func_175625_s(pos); }
    @Override public legacybridge.v1122.net.minecraft.block.state.IBlockState func_180495_p(legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return field_72815_e.func_180495_p(pos); }
    @Override public int func_175626_b(legacybridge.v1122.net.minecraft.util.math.BlockPos pos, int minLight) { return field_72815_e.func_175626_b(pos, minLight); }
    @Override public boolean func_175623_d(legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return field_72815_e.func_175623_d(pos); }
    @Override public legacybridge.v1122.net.minecraft.world.biome.Biome func_180494_b(legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return field_72815_e.func_180494_b(pos); }
    @Override public int func_175627_a(legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing side) { return field_72815_e.func_175627_a(pos, side); }
    @Override public legacybridge.v1122.net.minecraft.world.WorldType func_175624_G() { return field_72815_e.func_175624_G(); }
    @Override public boolean isSideSolid(legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing side, boolean ifAir) { return field_72815_e.isSideSolid(pos, side, ifAir); }
    protected ChunkCache() {}
    // ---- added by tools/stubgen --merge
    public boolean func_72806_N() {
        legacybridge.facade.Stub.hit("ChunkCache.func_72806_N()Z");
        return false;
    }
    public legacybridge.v1122.net.minecraft.tileentity.TileEntity func_190300_a(legacybridge.v1122.net.minecraft.util.math.BlockPos p0, legacybridge.v1122.net.minecraft.world.chunk.Chunk.EnumCreateEntityType p1) {
        legacybridge.facade.Stub.hit("ChunkCache.func_190300_a(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/chunk/Chunk$EnumCreateEntityType;)Lnet/minecraft/tileentity/TileEntity;");
        return null;
    }
}
