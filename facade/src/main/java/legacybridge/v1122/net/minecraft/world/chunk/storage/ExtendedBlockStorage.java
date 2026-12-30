package legacybridge.v1122.net.minecraft.world.chunk.storage;

/** One 16-high section of a chunk, read from the live world. shortcut: only the light and blocks mods ask for. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ExtendedBlockStorage {
    private final legacybridge.v1122.net.minecraft.world.chunk.Chunk chunk;
    private final int bottom;
    public ExtendedBlockStorage(legacybridge.v1122.net.minecraft.world.chunk.Chunk chunk, int bottom) { this.chunk = chunk; this.bottom = bottom; }
    private legacybridge.v1122.net.minecraft.util.math.BlockPos at(int x, int y, int z) { return new legacybridge.v1122.net.minecraft.util.math.BlockPos(chunk.field_76635_g * 16 + x, bottom + y, chunk.field_76647_h * 16 + z); }
    /** getBlockLight */
    public int func_76674_d(int x, int y, int z) { return chunk.func_177412_p().func_175642_b(legacybridge.v1122.net.minecraft.world.EnumSkyBlock.BLOCK, at(x, y, z)); }
    /** getSkyLight */
    public int func_76670_c(int x, int y, int z) { return chunk.func_177412_p().func_175642_b(legacybridge.v1122.net.minecraft.world.EnumSkyBlock.SKY, at(x, y, z)); }
    /** get */
    public legacybridge.v1122.net.minecraft.block.state.IBlockState func_177485_a(int x, int y, int z) { return chunk.func_177412_p().func_180495_p(at(x, y, z)); }
    /** getYLocation */
    public int func_76662_d() { return bottom; }
    // ---- added by tools/stubgen --merge
    public boolean func_76675_b() {
        legacybridge.facade.Stub.hit("ExtendedBlockStorage.func_76675_b()Z");
        return false;
    }
}
