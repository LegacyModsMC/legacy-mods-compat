// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraft.util.registry;

import java.util.*;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RegistrySimple<K, V> implements IRegistry<K, V> {
    /** registryObjects */
    public final Map<K, V> field_82596_a = func_148740_a();

    public RegistrySimple() {}

    /** createUnderlyingMap */
    protected Map<K, V> func_148740_a() { return new HashMap<>(); }

    public V func_82594_a(K key) { return field_82596_a.get(key); }

    public void func_82595_a(K key, V value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        field_82596_a.put(key, value);
    }

    public Set<K> func_148742_b() { return Collections.unmodifiableSet(field_82596_a.keySet()); }

    /** containsKey */
    public boolean func_148741_d(K key) { return field_82596_a.containsKey(key); }

    /** getRandomObject */
    public V func_186801_a(Random random) {
        List<V> values = new ArrayList<>(field_82596_a.values());
        return values.isEmpty() ? null : values.get(random.nextInt(values.size()));
    }

    public Iterator<V> iterator() { return field_82596_a.values().iterator(); }
}
