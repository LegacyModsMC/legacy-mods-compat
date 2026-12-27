// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraft.util.registry;

/** Unknown keys give the default value (e.g. the default dispenser behaviour). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RegistryDefaulted<K, V> extends RegistrySimple<K, V> {
    private final V defaultObject;

    public RegistryDefaulted(V defaultObject) { this.defaultObject = defaultObject; }
    protected RegistryDefaulted() { this(null); }

    public V func_82594_a(K key) {
        V v = super.func_82594_a(key);
        return v == null ? defaultObject : v;
    }
}
