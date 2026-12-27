package legacybridge.facade.registry;

import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraft.util.registry.RegistryNamespacedDefaultedByKey;
import legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry;
import legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry;

import java.util.Iterator;
import java.util.Random;
import java.util.Set;

/**
 * Block.REGISTRY / Item.REGISTRY: 1.12.2 Forge made these views of its registries (NamespacedWrapper);
 * so does this. With a default key (blocks: minecraft:air), unknown names and objects resolve to it.
 */
@SuppressWarnings({"unchecked", "rawtypes"})
public class NamespacedView<V extends IForgeRegistryEntry> extends RegistryNamespacedDefaultedByKey<ResourceLocation, V> {
    private final IForgeRegistry registry;
    private final ResourceLocation defaultKey;

    public NamespacedView(IForgeRegistry registry, ResourceLocation defaultKeyOrNull) {
        super(defaultKeyOrNull);
        this.registry = registry;
        this.defaultKey = defaultKeyOrNull;
    }

    @Override public V func_82594_a(ResourceLocation key) {
        V v = (V) registry.getValue(key);
        return v == null && defaultKey != null ? (V) registry.getValue(defaultKey) : v;
    }
    @Override public ResourceLocation func_177774_c(V value) {
        ResourceLocation k = registry.getKey(value);
        return k == null ? defaultKey : k;
    }
    /** getIDForObject */
    @Override public int func_148757_b(V value) { return ((LegacyRegistry) registry).idOf(value); }
    /** getObjectById (blocks: air for an unknown id) */
    @Override public V func_148754_a(int id) {
        V v = (V) ((LegacyRegistry) registry).byId(id);
        return v == null && defaultKey != null ? (V) registry.getValue(defaultKey) : v;
    }
    @Override public boolean func_148741_d(ResourceLocation key) { return registry.containsKey(key); }
    @Override public Set<ResourceLocation> func_148742_b() { return registry.getKeys(); }
    @Override public Iterator<V> iterator() { return registry.iterator(); }
    @Override public V func_186801_a(Random random) {
        var values = registry.getValues();
        return values.isEmpty() ? null : (V) values.get(random.nextInt(values.size()));
    }
    @Override public void func_82595_a(ResourceLocation key, V value) {
        throw new UnsupportedOperationException("Legacy Mods Compat: register " + key + " through the Forge registry (ForgeRegistries / RegistryEvent), not " + (defaultKey != null ? "Block" : "Item") + ".REGISTRY");
    }
    @Override public void func_177775_a(int id, ResourceLocation key, V value) { func_82595_a(key, value); }
}
