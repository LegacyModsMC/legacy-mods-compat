package legacybridge.v1122.net.minecraft.world.storage;

/** A dimension's view of another world info (1.12.2 gave every non-overworld one): all of it is the wrapped one's until a mod overrides a part. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class DerivedWorldInfo extends legacybridge.v1122.net.minecraft.world.storage.WorldInfo {
    private final legacybridge.v1122.net.minecraft.world.storage.WorldInfo parent;
    public DerivedWorldInfo(legacybridge.v1122.net.minecraft.world.storage.WorldInfo parent) { this.parent = parent; }
    @Override public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound getDimensionData(int id) { return parent.getDimensionData(id); }
    @Override public java.lang.String func_76065_j() { return parent.func_76065_j(); }
    public long func_76063_b() { return parent.func_76063_b(); }
    public int func_76079_c() { return parent.func_76079_c(); }
    public int func_76075_d() { return parent.func_76075_d(); }
    public int func_76074_e() { return parent.func_76074_e(); }
    public long func_82573_f() { return parent.func_82573_f(); }
    public long func_76073_f() { return parent.func_76073_f(); }
    public boolean func_76061_m() { return parent.func_76061_m(); }
    public int func_76071_n() { return parent.func_76071_n(); }
    public boolean func_76059_o() { return parent.func_76059_o(); }
    public int func_76083_p() { return parent.func_76083_p(); }
    public legacybridge.v1122.net.minecraft.world.GameType func_76077_q() { return parent.func_76077_q(); }
    public void func_82572_b(long p0) { parent.func_82572_b(p0); }
    public void func_76068_b(long p0) { parent.func_76068_b(p0); }
    public void func_176143_a(legacybridge.v1122.net.minecraft.util.math.BlockPos p0) { parent.func_176143_a(p0); }
    public void func_76069_a(boolean p0) { parent.func_76069_a(p0); }
    public void func_76090_f(int p0) { parent.func_76090_f(p0); }
    public void func_76084_b(boolean p0) { parent.func_76084_b(p0); }
    public void func_76080_g(int p0) { parent.func_76080_g(p0); }
    public boolean func_76089_r() { return parent.func_76089_r(); }
    public legacybridge.v1122.net.minecraft.world.WorldType func_76067_t() { return parent.func_76067_t(); }
    public void func_76085_a(legacybridge.v1122.net.minecraft.world.WorldType p0) { parent.func_76085_a(p0); }
    public legacybridge.v1122.net.minecraft.world.GameRules func_82574_x() { return parent.func_82574_x(); }
    public legacybridge.v1122.net.minecraft.world.EnumDifficulty func_176130_y() { return parent.func_176130_y(); }
    public void func_176144_a(legacybridge.v1122.net.minecraft.world.EnumDifficulty p0) { parent.func_176144_a(p0); }
    protected DerivedWorldInfo() { parent = null; }
}
