// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraft.util.registry;

/** 1.12.2 vanilla key -> value registry. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IRegistry<K, V> extends java.lang.Iterable<V> {
    /** getObject */
    V func_82594_a(K key);
    /** putObject */
    void func_82595_a(K key, V value);
    /** getKeys */
    java.util.Set<K> func_148742_b();
}
