// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraft.util.registry;

/** Namespaced registry where unknown keys/values resolve to the entry under a default key. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RegistryNamespacedDefaultedByKey<K, V> extends RegistryNamespaced<K, V> {
    private final K defaultValueKey;
    private V defaultValue;

    public RegistryNamespacedDefaultedByKey(K defaultValueKey) { this.defaultValueKey = defaultValueKey; }
    protected RegistryNamespacedDefaultedByKey() { this(null); }

    public void func_177775_a(int id, K key, V value) {
        if (defaultValueKey != null && defaultValueKey.equals(key)) defaultValue = value;
        super.func_177775_a(id, key, value);
    }

    public K func_177774_c(V value) {
        K k = super.func_177774_c(value);
        return k == null ? defaultValueKey : k;
    }

    public V func_82594_a(K key) {
        V v = super.func_82594_a(key);
        return v == null ? defaultValue : v;
    }

    public V func_148754_a(int id) {
        V v = super.func_148754_a(id);
        return v == null ? defaultValue : v;
    }
}
