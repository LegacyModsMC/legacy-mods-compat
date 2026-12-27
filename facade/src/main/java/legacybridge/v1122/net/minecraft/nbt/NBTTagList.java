// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (in-memory model; binary/JSON IO not yet).
package legacybridge.v1122.net.minecraft.nbt;

/** A list of tags that must all have one type (set by the first tag added). */
public class NBTTagList extends NBTBase implements java.lang.Iterable<NBTBase> {
    private static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger();
    private java.util.List<NBTBase> field_74747_a = new java.util.ArrayList<>(); // tagList
    private byte field_74746_b = 0;                                             // tagType

    public NBTTagList() {}

    @Override public byte func_74732_a() { return 9; }
    /** appendTag: a mismatching type is refused with a warning, as 1.12.2. */
    public void func_74742_a(NBTBase tag) {
        if (tag.func_74732_a() == 0) { LOG.warn("Invalid TagEnd added to ListTag"); return; }
        if (field_74746_b == 0) field_74746_b = tag.func_74732_a();
        else if (field_74746_b != tag.func_74732_a()) { LOG.warn("Adding mismatching tag types to tag list"); return; }
        field_74747_a.add(tag);
    }
    /** removeTag */
    public NBTBase func_74744_a(int i) { return field_74747_a.remove(i); }
    /** getCompoundTagAt: a new empty compound if out of range or not a compound. */
    public NBTTagCompound func_150305_b(int i) {
        if (i >= 0 && i < field_74747_a.size() && field_74747_a.get(i).func_74732_a() == 10) return (NBTTagCompound) field_74747_a.get(i);
        return new NBTTagCompound();
    }
    /** getStringTagAt */
    public String func_150307_f(int i) {
        if (i >= 0 && i < field_74747_a.size() && field_74747_a.get(i).func_74732_a() == 8) return field_74747_a.get(i).func_150285_a_();
        return "";
    }
    /** get */
    public NBTBase func_179238_g(int i) { return i >= 0 && i < field_74747_a.size() ? field_74747_a.get(i) : new NBTTagEnd(); }
    /** tagCount */
    public int func_74745_c() { return field_74747_a.size(); }
    /** getTagType */
    public int func_150303_d() { return field_74746_b; }
    @Override public boolean func_82582_d() { return field_74747_a.isEmpty(); }
    @Override public NBTTagList func_74737_b() {
        NBTTagList copy = new NBTTagList();
        copy.field_74746_b = field_74746_b;
        for (NBTBase t : field_74747_a) copy.field_74747_a.add(t.func_74737_b());
        return copy;
    }
    @Override public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < field_74747_a.size(); i++) sb.append(i == 0 ? "" : ",").append(field_74747_a.get(i));
        return sb.append(']').toString();
    }
    @Override public boolean equals(Object o) {
        return super.equals(o) && field_74746_b == ((NBTTagList) o).field_74746_b && field_74747_a.equals(((NBTTagList) o).field_74747_a);
    }
    @Override public int hashCode() { return super.hashCode() ^ field_74747_a.hashCode(); }
    @Override public java.util.Iterator<NBTBase> iterator() { return field_74747_a.iterator(); }
    /** getIntAt: 0 if out of range or not an int */
    public int func_186858_c(int p0) { return p0 >= 0 && p0 < field_74747_a.size() && field_74747_a.get(p0) instanceof NBTTagInt n ? n.func_150287_d() : 0; }
    /** getDoubleAt: 0 if out of range or not a double */
    public double func_150309_d(int i) { return i >= 0 && i < field_74747_a.size() && field_74747_a.get(i) instanceof NBTTagDouble d ? d.func_150286_g() : 0D; }
    /** getFloatAt: 0 if out of range or not a float */
    public float func_150308_e(int i) { return i >= 0 && i < field_74747_a.size() && field_74747_a.get(i) instanceof NBTTagFloat f ? f.func_150288_h() : 0F; }
    // ---- added by tools/stubgen --merge
    /** set: replaces the tag at an index; same checks as add */
    public void func_150304_a(int i, NBTBase tag) {
        if (tag.func_74732_a() == 0) { LOG.warn("Invalid TagEnd added to ListTag"); return; }
        if (i < 0 || i >= field_74747_a.size()) { LOG.warn("index out of bounds to set tag in tag list"); return; }
        if (field_74746_b == 0) field_74746_b = tag.func_74732_a();
        else if (field_74746_b != tag.func_74732_a()) { LOG.warn("Adding mismatching tag types to tag list"); return; }
        field_74747_a.set(i, tag);
    }
    /** getIntArrayAt: empty if out of range or not an int array */
    public int[] func_150306_c(int p0) { return p0 >= 0 && p0 < field_74747_a.size() && field_74747_a.get(p0) instanceof NBTTagIntArray n ? n.func_150302_c() : new int[0]; }
}
