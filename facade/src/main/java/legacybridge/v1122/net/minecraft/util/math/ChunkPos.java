// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util.math;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ChunkPos {
    public final int field_77276_a; // x
    public final int field_77275_b; // z
    public ChunkPos(int x, int z) { field_77276_a = x; field_77275_b = z; }
    public ChunkPos(legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { this(pos.func_177958_n() >> 4, pos.func_177952_p() >> 4); }
    protected ChunkPos() { this(0, 0); }
    /** asLong */
    public static long func_77272_a(int x, int z) { return (long) x & 4294967295L | ((long) z & 4294967295L) << 32; }
    @Override public int hashCode() { int i = 1664525 * field_77276_a + 1013904223, j = 1664525 * (field_77275_b ^ -559038737) + 1013904223; return i ^ j; }
    @Override public boolean equals(java.lang.Object o) { return o instanceof ChunkPos c && c.field_77276_a == field_77276_a && c.field_77275_b == field_77275_b; }
    @Override public String toString() { return "[" + field_77276_a + ", " + field_77275_b + "]"; }
    /** getXStart */ public int func_180334_c() { return field_77276_a << 4; }
    /** getZStart */ public int func_180333_d() { return field_77275_b << 4; }
    /** getXEnd */ public int func_180332_e() { return (field_77276_a << 4) + 15; }
    /** getZEnd */ public int func_180330_f() { return (field_77275_b << 4) + 15; }
    /** getBlock: a block position inside this chunk */
    public legacybridge.v1122.net.minecraft.util.math.BlockPos func_180331_a(int x, int y, int z) { return new legacybridge.v1122.net.minecraft.util.math.BlockPos((field_77276_a << 4) + x, y, (field_77275_b << 4) + z); }
}
