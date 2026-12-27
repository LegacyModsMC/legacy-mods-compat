package legacybridge.v1122.net.minecraft.world.chunk;

/** A 16x256x16 block buffer a chunk generator fills before the chunk exists (own implementation). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ChunkPrimer {
    private final legacybridge.v1122.net.minecraft.block.state.IBlockState[] states = new legacybridge.v1122.net.minecraft.block.state.IBlockState[65536];
    private static int idx(int x, int y, int z) { return x << 12 | z << 8 | y; }
    private static boolean inside(int x, int y, int z) { return (x | z) >>> 4 == 0 && y >>> 8 == 0; }
    public ChunkPrimer() {}
    /** getBlockState: air for unset or out-of-range cells */
    public legacybridge.v1122.net.minecraft.block.state.IBlockState func_177856_a(int x, int y, int z) {
        legacybridge.v1122.net.minecraft.block.state.IBlockState s = inside(x, y, z) ? states[idx(x, y, z)] : null;
        return s != null ? s : air();
    }
    /** setBlockState: out-of-range writes are ignored */
    public void func_177855_a(int x, int y, int z, legacybridge.v1122.net.minecraft.block.state.IBlockState s) {
        if (inside(x, y, z)) states[idx(x, y, z)] = s;
    }
    /** for the backend: the state at x,y,z, or null where nothing was set (so it can skip air) */
    public legacybridge.v1122.net.minecraft.block.state.IBlockState legacyBridgeState(int x, int y, int z) { return inside(x, y, z) ? states[idx(x, y, z)] : null; }
    private static legacybridge.v1122.net.minecraft.block.state.IBlockState air() {
        legacybridge.v1122.net.minecraft.block.Block a = legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a;
        return a == null ? null : a.func_176223_P();
    }
}
