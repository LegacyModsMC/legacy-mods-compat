// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (in-memory model; binary/JSON IO not yet).
package legacybridge.v1122.net.minecraft.nbt;

public class NBTTagString extends NBTBase {
    private final String data;
    public NBTTagString(String data) { this.data = java.util.Objects.requireNonNull(data, "Null string not allowed"); }
    public NBTTagString() { this(""); }
    @Override public byte func_74732_a() { return 8; }
    @Override public NBTBase func_74737_b() { return new NBTTagString(data); }
    @Override public boolean func_82582_d() { return data.isEmpty(); }
    @Override public String func_150285_a_() { return data; }
    @Override public String toString() { return quoteAndEscape(data); }
    @Override public boolean equals(Object o) { return super.equals(o) && data.equals(((NBTTagString) o).data); }
    @Override public int hashCode() { return super.hashCode() ^ data.hashCode(); }
    static String quoteAndEscape(String s) { return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""; }
}
