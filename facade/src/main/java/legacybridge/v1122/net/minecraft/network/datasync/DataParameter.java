package legacybridge.v1122.net.minecraft.network.datasync;

public class DataParameter<T> {
    private int field_187157_a = -1;
    private DataSerializer field_187158_b;
    public int func_187155_a() { return field_187157_a; } // getId
    public DataSerializer func_187156_b() { return field_187158_b; } // getSerializer
    public DataParameter() {}
    public DataParameter(int p0, DataSerializer p1) {
        field_187157_a = p0; field_187158_b = p1;
    }
}
