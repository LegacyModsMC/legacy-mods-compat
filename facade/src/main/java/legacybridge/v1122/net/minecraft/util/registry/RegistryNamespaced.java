// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraft.util.registry;

import java.util.*;

/** Key <-> value with numeric ids (1.12.2 used these for block/item ids). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RegistryNamespaced<K, V> extends RegistrySimple<K, V> implements legacybridge.v1122.net.minecraft.util.IObjectIntIterable<V> {
    private final List<V> byId = new ArrayList<>();
    private final IdentityHashMap<V, Integer> idOf = new IdentityHashMap<>();
    /** inverseObjectRegistry */
    public final Map<V, K> field_148758_b = new IdentityHashMap<>();

    public RegistryNamespaced() {}

    /** register(id, key, value) */
    public void func_177775_a(int id, K key, V value) {
        while (byId.size() <= id) byId.add(null);
        byId.set(id, value);
        idOf.put(value, id);
        func_82595_a(key, value);
    }

    public void func_82595_a(K key, V value) {
        super.func_82595_a(key, value);
        field_148758_b.put(value, key);
    }

    /** getNameForObject */
    public K func_177774_c(V value) { return field_148758_b.get(value); }

    public boolean func_148741_d(K key) { return super.func_148741_d(key); }

    /** getIDForObject: -1 when unknown */
    public int func_148757_b(V value) { Integer i = idOf.get(value); return i == null ? -1 : i; }

    /** getObjectById */
    public V func_148754_a(int id) { return id >= 0 && id < byId.size() ? byId.get(id) : null; }

    public V func_82594_a(K key) { return super.func_82594_a(key); }

    public Iterator<V> iterator() {
        List<V> out = new ArrayList<>();
        for (V v : byId) if (v != null) out.add(v);
        return out.iterator();
    }
}
