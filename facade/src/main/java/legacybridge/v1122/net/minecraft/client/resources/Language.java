package legacybridge.v1122.net.minecraft.client.resources;

/** 1.12.2's language: code ("en_us"), region, name, right-to-left. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Language implements java.lang.Comparable<Language> {
    private final String code, region, name;
    private final boolean bidirectional;
    public Language(String code, String region, String name, boolean bidirectional) { this.code = code; this.region = region; this.name = name; this.bidirectional = bidirectional; }
    /** getLanguageCode */
    public String func_135034_a() { return code; }
    /** isBidirectional */
    public boolean func_135035_b() { return bidirectional; }
    public String toString() { return String.format("%s (%s)", name, region); }
    public boolean equals(Object o) { return this == o || o instanceof Language l && code.equals(l.code); }
    public int hashCode() { return code.hashCode(); }
    public int compareTo(Language o) { return code.compareTo(o.code); }
    // ---- added by tools/stubgen --merge
    public java.util.Locale getJavaLocale() {
        String[] p = code.split("_", 2); // "en_us"
        return p.length == 1 ? java.util.Locale.of(p[0]) : java.util.Locale.of(p[0], p[1].toUpperCase(java.util.Locale.ROOT));
    }
}
