// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (in-memory model; binary/JSON IO not yet).
package legacybridge.v1122.net.minecraft.nbt;

public abstract class NBTBase {
    /** getId: the tag type (0 end, 1 byte, 2 short, 3 int, 4 long, 5 float, 6 double, 8 string, 9 list, 10 compound, 11 int array). */
    public abstract byte func_74732_a();
    /** copy */
    public abstract NBTBase func_74737_b();
    /** isEmpty */
    public boolean func_82582_d() { return false; }
    /** getString: a string tag's value, otherwise its text form. */
    protected String func_150285_a_() { return toString(); }
    @Override public boolean equals(Object o) { return o instanceof NBTBase b && func_74732_a() == b.func_74732_a(); }
    @Override public int hashCode() { return func_74732_a(); }
    protected NBTBase() {}
    // ---- added by tools/stubgen --merge
    public java.lang.String toString() {
        legacybridge.facade.Stub.hit("NBTBase.toString()Ljava/lang/String;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    public static final java.lang.String[] field_82578_b = {"END", "BYTE", "SHORT", "INT", "LONG", "FLOAT", "DOUBLE", "BYTE[]", "STRING", "LIST", "COMPOUND", "INT[]", "LONG[]"}; // NBT_TYPES, vanilla 1.12.2
}
