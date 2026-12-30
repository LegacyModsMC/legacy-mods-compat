// Started as a GENERATED STUB (tools/stubgen); hand-implemented as a plain set.
package legacybridge.v1122.net.minecraft.util;

/** 1.12.2's per-section entity set (Chunk.getEntityLists). shortcut: no getByClass; add when a mod asks for it. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ClassInheritanceMultiMap extends java.util.AbstractSet {
    private final java.util.LinkedHashSet all = new java.util.LinkedHashSet();
    public ClassInheritanceMultiMap() {}
    @Override public boolean add(java.lang.Object p0) { return all.add(p0); }
    @Override public boolean remove(java.lang.Object p0) { return all.remove(p0); }
    @Override public boolean contains(java.lang.Object p0) { return all.contains(p0); }
    @Override public java.util.Iterator iterator() { return all.iterator(); }
    @Override public int size() { return all.size(); }
}
