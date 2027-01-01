package legacybridge.v1122.net.minecraft.stats;

public class StatBase {
    protected StatBase() { field_75978_a = null; field_75976_b = null; }
    public String field_75975_e;
    /** DEFAULT / TIME / DISTANCE formatters (shortcut: all plain; the value is not shown anywhere yet). */
    public static IStatType field_75980_h = new IStatType() {};
    public static IStatType field_75981_i = new IStatType() {};
    public static IStatType field_75979_j = new IStatType() {};
    public final legacybridge.v1122.net.minecraft.util.text.ITextComponent field_75978_a;
    public final IStatType field_75976_b;
    public StatBase(String p0, legacybridge.v1122.net.minecraft.util.text.ITextComponent p1, IStatType p2) {
        field_75975_e = p0; field_75978_a = p1; field_75976_b = p2;
    }
    /** initIndependentStat. shortcut: statistics are not stored or shown. */
    public StatBase func_75966_h() { return this; }
    /** registerStat. */
    public StatBase func_75971_g() { return this; }
}
