// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics.
package legacybridge.v1122.net.minecraft.util;

import java.util.Locale;

/** 1.12.2 "namespace:path" id. Both parts are lower-cased; a missing namespace means "minecraft". */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ResourceLocation implements java.lang.Comparable<legacybridge.v1122.net.minecraft.util.ResourceLocation> {
    public final String field_110626_a; // namespace
    public final String field_110625_b; // path

    protected ResourceLocation(int unused, String... parts) {
        this.field_110626_a = parts[0] == null || parts[0].isEmpty() ? "minecraft" : parts[0].toLowerCase(Locale.ROOT);
        this.field_110625_b = parts[1].toLowerCase(Locale.ROOT);
    }

    public ResourceLocation(java.lang.String p0) { this(0, func_177516_a(p0)); }

    public ResourceLocation(java.lang.String p0, java.lang.String p1) { this(0, p0, p1); }

    protected ResourceLocation() { this("minecraft", ""); }

    /**
     * splitObjectName: "ns:b" -> [ns, b]; "b" -> [minecraft, b]. 1.12.2 quirk kept on purpose: a
     * ONE-character namespace is ignored ("a:b" -> minecraft:b); checked against the 1.12.2 bytecode.
     */
    protected static String[] func_177516_a(String s) {
        String[] out = {"minecraft", s};
        int i = s.indexOf(':');
        if (i >= 0) {
            out[1] = s.substring(i + 1);
            if (i > 1) out[0] = s.substring(0, i);
        }
        return out;
    }

    /** getPath */
    public java.lang.String func_110623_a() { return field_110625_b; }
    /** getNamespace */
    public java.lang.String func_110624_b() { return field_110626_a; }

    public java.lang.String toString() { return field_110626_a + ':' + field_110625_b; }

    public boolean equals(java.lang.Object p0) {
        return this == p0 || p0 instanceof ResourceLocation r && field_110626_a.equals(r.field_110626_a) && field_110625_b.equals(r.field_110625_b);
    }

    public int hashCode() { return 31 * field_110626_a.hashCode() + field_110625_b.hashCode(); }

    public int compareTo(ResourceLocation p0) {
        int c = field_110626_a.compareTo(p0.field_110626_a);
        return c != 0 ? c : field_110625_b.compareTo(p0.field_110625_b);
    }
}
