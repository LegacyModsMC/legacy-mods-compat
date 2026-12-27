// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (in-memory model; binary/JSON IO not yet).
package legacybridge.v1122.net.minecraft.nbt;

public class NBTTagIntArray extends NBTBase {
    private final int[] data;
    public NBTTagIntArray(int[] data) { this.data = data; }
    /** getIntArray: the live array, as 1.12.2. */
    public int[] func_150302_c() { return data; }
    @Override public byte func_74732_a() { return 11; }
    @Override public NBTBase func_74737_b() { return new NBTTagIntArray(data.clone()); }
    @Override public boolean func_82582_d() { return data.length == 0; }
    @Override public String toString() {
        StringBuilder sb = new StringBuilder("[I;");
        for (int i = 0; i < data.length; i++) sb.append(i == 0 ? "" : ",").append(data[i]);
        return sb.append(']').toString();
    }
    @Override public boolean equals(Object o) { return super.equals(o) && java.util.Arrays.equals(data, ((NBTTagIntArray) o).data); }
    @Override public int hashCode() { return super.hashCode() ^ java.util.Arrays.hashCode(data); }
}
