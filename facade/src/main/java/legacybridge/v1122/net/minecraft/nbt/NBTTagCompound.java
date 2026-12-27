// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (in-memory model; binary/JSON IO not yet).
package legacybridge.v1122.net.minecraft.nbt;

/** Named tags. Typed getters return 0 / "" / a new empty tag when the key is missing or holds another type, as 1.12.2. */
public class NBTTagCompound extends NBTBase {
    private static final java.util.regex.Pattern SIMPLE_VALUE = java.util.regex.Pattern.compile("[A-Za-z0-9._+-]+");
    public final java.util.Map<String, NBTBase> field_74784_a = new java.util.HashMap<>(); // tagMap

    public NBTTagCompound() {}

    @Override public byte func_74732_a() { return 10; }
    /** getKeySet (live, as 1.12.2) */
    public java.util.Set<String> func_150296_c() { return field_74784_a.keySet(); }
    /** getSize */
    public int func_186856_d() { return field_74784_a.size(); }

    public void func_74782_a(String key, NBTBase value) { field_74784_a.put(key, java.util.Objects.requireNonNull(value, "Invalid null NBT value with key " + key)); }
    public void func_74774_a(String key, byte v) { field_74784_a.put(key, new NBTTagByte(v)); }
    public void func_74777_a(String key, short v) { field_74784_a.put(key, new NBTTagShort(v)); }
    public void func_74768_a(String key, int v) { field_74784_a.put(key, new NBTTagInt(v)); }
    public void func_74772_a(String key, long v) { field_74784_a.put(key, new NBTTagLong(v)); }
    public void func_74776_a(String key, float v) { field_74784_a.put(key, new NBTTagFloat(v)); }
    public void func_74780_a(String key, double v) { field_74784_a.put(key, new NBTTagDouble(v)); }
    public void func_74778_a(String key, String v) { field_74784_a.put(key, new NBTTagString(v)); }
    public void func_74783_a(String key, int[] v) { field_74784_a.put(key, new NBTTagIntArray(v)); }
    public void func_74757_a(String key, boolean v) { func_74774_a(key, (byte) (v ? 1 : 0)); }

    /** getTag */
    public NBTBase func_74781_a(String key) { return field_74784_a.get(key); }
    /** getTagId: 0 when missing */
    public byte func_150299_b(String key) { NBTBase t = field_74784_a.get(key); return t == null ? 0 : t.func_74732_a(); }
    public boolean func_74764_b(String key) { return field_74784_a.containsKey(key); }
    /** hasKey(key, type); type 99 means "any number". */
    public boolean func_150297_b(String key, int type) {
        int id = func_150299_b(key);
        return id == type || type == 99 && id >= 1 && id <= 6;
    }
    private NBTPrimitive number(String key) { return func_150297_b(key, 99) ? (NBTPrimitive) field_74784_a.get(key) : null; }
    public byte func_74771_c(String key) { NBTPrimitive n = number(key); return n == null ? 0 : n.func_150290_f(); }
    public short func_74765_d(String key) { NBTPrimitive n = number(key); return n == null ? 0 : n.func_150289_e(); }
    public int func_74762_e(String key) { NBTPrimitive n = number(key); return n == null ? 0 : n.func_150287_d(); }
    public long func_74763_f(String key) { NBTPrimitive n = number(key); return n == null ? 0L : n.func_150291_c(); }
    public float func_74760_g(String key) { NBTPrimitive n = number(key); return n == null ? 0F : n.func_150288_h(); }
    public double func_74769_h(String key) { NBTPrimitive n = number(key); return n == null ? 0D : n.func_150286_g(); }
    public String func_74779_i(String key) { return func_150297_b(key, 8) ? field_74784_a.get(key).func_150285_a_() : ""; }
    public int[] func_74759_k(String key) { return func_150297_b(key, 11) ? ((NBTTagIntArray) field_74784_a.get(key)).func_150302_c() : new int[0]; }
    public NBTTagCompound func_74775_l(String key) { return func_150297_b(key, 10) ? (NBTTagCompound) field_74784_a.get(key) : new NBTTagCompound(); }
    /** getTagList: a new empty list if missing, or if the list holds another element type. */
    public NBTTagList func_150295_c(String key, int type) {
        if (func_150299_b(key) == 9) {
            NBTTagList list = (NBTTagList) field_74784_a.get(key);
            return !list.func_82582_d() && list.func_150303_d() != type ? new NBTTagList() : list;
        }
        return new NBTTagList();
    }
    public boolean func_74767_n(String key) { return func_74771_c(key) != 0; }
    public void func_82580_o(String key) { field_74784_a.remove(key); }
    @Override public boolean func_82582_d() { return field_74784_a.isEmpty(); }

    /** copy (deep) */
    @Override public NBTTagCompound func_74737_b() {
        NBTTagCompound copy = new NBTTagCompound();
        field_74784_a.forEach((k, v) -> copy.field_74784_a.put(k, v.func_74737_b()));
        return copy;
    }
    /** merge: other's entries win; nested compounds merge recursively. */
    public void func_179237_a(NBTTagCompound other) {
        for (String k : other.field_74784_a.keySet()) {
            NBTBase v = other.field_74784_a.get(k);
            if (v.func_74732_a() == 10 && func_150297_b(k, 10)) func_74775_l(k).func_179237_a((NBTTagCompound) v);
            else field_74784_a.put(k, v.func_74737_b());
        }
    }
    @Override public String toString() {
        StringBuilder sb = new StringBuilder("{");
        for (var e : field_74784_a.entrySet()) {
            if (sb.length() != 1) sb.append(',');
            sb.append(SIMPLE_VALUE.matcher(e.getKey()).matches() ? e.getKey() : NBTTagString.quoteAndEscape(e.getKey())).append(':').append(e.getValue());
        }
        return sb.append('}').toString();
    }
    @Override public boolean equals(Object o) { return super.equals(o) && field_74784_a.equals(((NBTTagCompound) o).field_74784_a); }
    @Override public int hashCode() { return super.hashCode() ^ field_74784_a.hashCode(); }
    // ---- added by tools/stubgen --merge
    /** setUniqueId: {key}Most / {key}Least */
    public void func_186854_a(java.lang.String key, java.util.UUID id) { func_74772_a(key + "Most", id.getMostSignificantBits()); func_74772_a(key + "Least", id.getLeastSignificantBits()); }
    /** getUniqueId */
    public java.util.UUID func_186857_a(java.lang.String key) { return new java.util.UUID(func_74763_f(key + "Most"), func_74763_f(key + "Least")); }
    /** setByteArray */
    public void func_74773_a(java.lang.String key, byte[] value) { field_74784_a.put(key, new NBTTagByteArray(value)); }
    /** getByteArray */
    public byte[] func_74770_j(java.lang.String key) { return func_150297_b(key, 7) ? ((NBTTagByteArray) field_74784_a.get(key)).func_150292_c() : new byte[0]; }
    /** hasUniqueId */
    public boolean func_186855_b(java.lang.String p0) { return func_150297_b(p0 + "Most", 99) && func_150297_b(p0 + "Least", 99); }
}
