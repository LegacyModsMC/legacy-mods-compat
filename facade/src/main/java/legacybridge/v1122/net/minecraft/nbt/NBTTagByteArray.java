// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics.
package legacybridge.v1122.net.minecraft.nbt;

public class NBTTagByteArray extends NBTBase {
    private final byte[] data;
    public NBTTagByteArray(byte[] data) { this.data = data; }
    /** getByteArray: the live array, as 1.12.2. */
    public byte[] func_150292_c() { return data; }
    @Override public byte func_74732_a() { return 7; }
    @Override public NBTBase func_74737_b() { return new NBTTagByteArray(data.clone()); }
    @Override public boolean func_82582_d() { return data.length == 0; }
    @Override public String toString() {
        StringBuilder sb = new StringBuilder("[B;");
        for (int i = 0; i < data.length; i++) sb.append(i == 0 ? "" : ",").append(data[i]).append('B');
        return sb.append(']').toString();
    }
    @Override public boolean equals(Object o) { return super.equals(o) && java.util.Arrays.equals(data, ((NBTTagByteArray) o).data); }
    @Override public int hashCode() { return super.hashCode() ^ java.util.Arrays.hashCode(data); }
}
