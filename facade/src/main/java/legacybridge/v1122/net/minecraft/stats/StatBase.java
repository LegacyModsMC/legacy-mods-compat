// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.stats;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class StatBase {
    protected StatBase() { field_75978_a = null; field_75976_b = null; }
    // ---- added by tools/stubgen --merge
    public java.lang.String field_75975_e;
    /** DEFAULT / TIME / DISTANCE formatters (shortcut: all plain; the value is not shown anywhere yet). */
    public static legacybridge.v1122.net.minecraft.stats.IStatType field_75980_h = new IStatType() {};
    public static legacybridge.v1122.net.minecraft.stats.IStatType field_75981_i = new IStatType() {};
    public static legacybridge.v1122.net.minecraft.stats.IStatType field_75979_j = new IStatType() {};
    public final legacybridge.v1122.net.minecraft.util.text.ITextComponent field_75978_a;
    public final legacybridge.v1122.net.minecraft.stats.IStatType field_75976_b;
    public StatBase(java.lang.String p0, legacybridge.v1122.net.minecraft.util.text.ITextComponent p1, legacybridge.v1122.net.minecraft.stats.IStatType p2) {
        field_75975_e = p0; field_75978_a = p1; field_75976_b = p2;
    }
    /** initIndependentStat. shortcut: statistics are not stored or shown. */
    public legacybridge.v1122.net.minecraft.stats.StatBase func_75966_h() { return this; }
    /** registerStat. */
    public legacybridge.v1122.net.minecraft.stats.StatBase func_75971_g() { return this; }
}
