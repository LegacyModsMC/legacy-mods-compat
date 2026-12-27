// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (in-memory model; binary/JSON IO not yet).
package legacybridge.v1122.net.minecraft.nbt;

public class NBTTagFloat extends NBTPrimitive {
    private final float data;
    public NBTTagFloat(float data) { this.data = data; }
    @Override public byte func_74732_a() { return 5; }
    @Override public NBTBase func_74737_b() { return new NBTTagFloat(data); }
    @Override public long func_150291_c() { return (long) data; }
    @Override public int func_150287_d() { return (int) Math.floor(data); }
    @Override public short func_150289_e() { return (short) ((int) Math.floor(data) & 65535); }
    @Override public byte func_150290_f() { return (byte) ((int) Math.floor(data) & 255); }
    @Override public double func_150286_g() { return data; }
    @Override public float func_150288_h() { return (float) data; }
    @Override public String toString() { return data + "f"; }
    @Override public boolean equals(Object o) { return super.equals(o) && ((NBTTagFloat) o).data == data; }
    @Override public int hashCode() { return super.hashCode() ^ Float.floatToIntBits(data); }
}
