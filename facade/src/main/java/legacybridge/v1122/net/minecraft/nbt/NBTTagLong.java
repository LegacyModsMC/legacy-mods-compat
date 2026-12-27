// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (in-memory model; binary/JSON IO not yet).
package legacybridge.v1122.net.minecraft.nbt;

public class NBTTagLong extends NBTPrimitive {
    private final long data;
    public NBTTagLong(long data) { this.data = data; }
    @Override public byte func_74732_a() { return 4; }
    @Override public NBTBase func_74737_b() { return new NBTTagLong(data); }
    @Override public long func_150291_c() { return data; }
    @Override public int func_150287_d() { return (int) data; }
    @Override public short func_150289_e() { return (short) (data & 65535L); }
    @Override public byte func_150290_f() { return (byte) (data & 255L); }
    @Override public double func_150286_g() { return data; }
    @Override public float func_150288_h() { return (float) data; }
    @Override public String toString() { return data + "L"; }
    @Override public boolean equals(Object o) { return super.equals(o) && ((NBTTagLong) o).data == data; }
    @Override public int hashCode() { return super.hashCode() ^ (int) (data ^ data >>> 32); }
}
