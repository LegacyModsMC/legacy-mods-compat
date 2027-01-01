package legacybridge.v1122.net.minecraft.world.chunk.storage;

/** One 16-high section of a chunk, read from the live world. shortcut: only the light and blocks mods ask for. */
public class ExtendedBlockStorage {
    private final legacybridge.v1122.net.minecraft.world.chunk.Chunk chunk;
    private final int bottom;
    public ExtendedBlockStorage(legacybridge.v1122.net.minecraft.world.chunk.Chunk chunk, int bottom) { this.chunk = chunk; this.bottom = bottom; }
    private legacybridge.v1122.net.minecraft.util.math.BlockPos at(int x, int y, int z) { return new legacybridge.v1122.net.minecraft.util.math.BlockPos(chunk.field_76635_g * 16 + x, bottom + y, chunk.field_76647_h * 16 + z); }
    /** getBlockLight */
    public int func_76674_d(int x, int y, int z) { return chunk.func_177412_p().func_175642_b(legacybridge.v1122.net.minecraft.world.EnumSkyBlock.BLOCK, at(x, y, z)); }
    /** getSkyLight */
    public int func_76670_c(int x, int y, int z) { return chunk.func_177412_p().func_175642_b(legacybridge.v1122.net.minecraft.world.EnumSkyBlock.SKY, at(x, y, z)); }
    /** get. A chunk that has unloaded reads as air: a mod's own thread (Mystcraft's counting) must not wait for the server to load it, which may be waiting for that thread */
    public legacybridge.v1122.net.minecraft.block.state.IBlockState func_177485_a(int x, int y, int z) {
        var pos = at(x, y, z);
        return chunk.func_177412_p().func_175667_e(pos) ? chunk.func_177412_p().func_180495_p(pos) : legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a.func_176223_P();
    }
    /** getYLocation */
    public int func_76662_d() { return bottom; }
    /** needsRandomTick */
    public boolean func_76675_b() {
        return chunk.func_177412_p() instanceof legacybridge.facade.world.BridgedWorld w && w.access() != null && w.access().randomlyTicks(chunk.field_76635_g * 16, bottom, chunk.field_76647_h * 16);
    }
}
