package legacybridge.v1122.net.minecraft.util;

import java.util.*;

/** 1.12.2's number <-> object table (by identity). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class IntIdentityHashBiMap<K> implements IObjectIntIterable<K> {
    private final List<K> byId = new ArrayList<>();
    private final IdentityHashMap<K, Integer> idOf = new IdentityHashMap<>();
    public IntIdentityHashBiMap(int size) {}
    /** getId: -1 when unknown */
    public int func_186815_a(K o) { return idOf.getOrDefault(o, -1); }
    /** get */
    public K func_186813_a(int id) { return id >= 0 && id < byId.size() ? byId.get(id) : null; }
    /** add, under the next free id */
    public int func_186808_c(K o) { int id = byId.size(); func_186814_a(o, id); return id; }
    /** put */
    public void func_186814_a(K o, int id) { while (byId.size() <= id) byId.add(null); byId.set(id, o); idOf.put(o, id); }
    /** size */
    public int func_186810_b() { return idOf.size(); }
    public Iterator<K> iterator() { return byId.stream().filter(Objects::nonNull).iterator(); }
}
