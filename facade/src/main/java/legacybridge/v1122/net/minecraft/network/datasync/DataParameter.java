// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.network.datasync;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class DataParameter<T> {
    private int field_187157_a = -1;
    private legacybridge.v1122.net.minecraft.network.datasync.DataSerializer field_187158_b;
    public int func_187155_a() { return field_187157_a; } // getId
    public legacybridge.v1122.net.minecraft.network.datasync.DataSerializer func_187156_b() { return field_187158_b; } // getSerializer
    public DataParameter() {}
    // ---- added by tools/stubgen --merge
    public DataParameter(int p0, legacybridge.v1122.net.minecraft.network.datasync.DataSerializer p1) {
        field_187157_a = p0; field_187158_b = p1;
    }
}
