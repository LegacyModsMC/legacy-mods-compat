package legacybridge.facade.registry;

import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.fml.common.Loader;
import legacybridge.v1122.net.minecraftforge.fml.common.ModContainer;
import legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry;
import legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryModifiable;

import java.util.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * A 1.12.2 Forge registry holding the LEGACY objects (Tier 2). It never contains modern objects:
 * Tier 3 reads it at modern registration time and creates a bridge object per entry (DECISIONS D12).
 * Rules follow 1.12.2's ForgeRegistry: names required, no object under two names; a second object under
 * a name overrides the first if a mod is active (Forge's default), else it's an error. Once Tier 3 has taken its snapshot the registry is frozen, and a late registration fails
 * with a clear message (it could never reach the modern game).
 */
@SuppressWarnings({"rawtypes", "unchecked"})
/** extends the stub ForgeRegistry only so mods that cast ForgeRegistries.X to ForgeRegistry (IC2 Classic) get this class. */
public final class LegacyRegistry<V extends IForgeRegistryEntry> extends legacybridge.v1122.net.minecraftforge.registries.ForgeRegistry implements IForgeRegistryModifiable, Iterable {
    private static final Logger LOG = LogManager.getLogger("LegacyBridge");

    private final ResourceLocation name;
    private final Class<V> type;
    private final Map<ResourceLocation, V> byName = new LinkedHashMap<>();
    /** 1.12.2 numeric ids, by name in registration order (an override keeps the name's id). A world keeps its own and a joining client takes the server's ({@link #useIds}). */
    private final Map<ResourceLocation, Integer> ids = new java.util.HashMap<>();
    private final List<ResourceLocation> idNames = new java.util.ArrayList<>();
    private final Map<V, ResourceLocation> byValue = new IdentityHashMap<>();
    private final Map<ResourceLocation, String> owners = new HashMap<>();
    private volatile String frozenBy;

    /** Called after each successful add (1.12.2's registry "add callbacks", e.g. block -> item). */
    private final java.util.function.Consumer<V> onAdd;

    public LegacyRegistry(String name, Class<V> type) { this(name, type, v -> {}); }

    public LegacyRegistry(String name, Class<V> type, java.util.function.Consumer<V> onAdd) {
        this.name = new ResourceLocation(name);
        this.type = type;
        this.onAdd = onAdd;
    }

    public ResourceLocation name() { return name; }

    @Override public Class getRegistrySuperType() { return type; }

    @Override
    public synchronized void register(IForgeRegistryEntry value) {
        if (frozenBy != null)
            throw new IllegalStateException("Legacy Mods Compat: " + value + " was registered in " + name + " after " + frozenBy
                    + "; 1.12.2 content must be registered during preInit or the registry events to reach the modern game");
        if (value == null) throw new NullPointerException("Can't add null-object to the registry, name " + name);
        ResourceLocation key = value.getRegistryName();
        if (key == null) throw new NullPointerException("Can't use a null-name for the registry, object " + value);
        if (!type.isInstance(value)) throw new IllegalArgumentException("Object " + value + " is not a " + type.getSimpleName() + " (registry " + name + ")");
        V v = (V) value;
        ResourceLocation oldKey = byValue.get(v);
        if (oldKey != null && !oldKey.equals(key))
            throw new IllegalArgumentException(String.format("The object %s{%x} has been registered twice, using the names %s and %s.",
                    value, System.identityHashCode(value), oldKey, key));
        V old = byName.get(key);
        if (old == v) {
            LOG.warn("The object " + value + " has been registered twice for the same name " + key + ".");
            return;
        }
        ModContainer mc = Loader.instance().activeModContainer();
        if (old != null) {
            // 1.12.2 Forge registries allow overrides by default: the active mod's entry replaces the old one.
            if (mc == null) throw new IllegalStateException(String.format("Could not determine owner for the override on %s. Value: %s", key, value));
            LOG.info("Registry override: {} replaced by {} from {}", key, value, mc.getModId());
            byValue.remove(old);
        }
        byName.put(key, v);
        byValue.put(v, key);
        if (ids.putIfAbsent(key, idNames.size()) == null) idNames.add(key);
        owners.put(key, mc == null ? key.func_110624_b() : mc.getModId());
        added(v, old);
    }

    @Override public void registerAll(IForgeRegistryEntry[] values) { for (IForgeRegistryEntry v : values) register(v); }
    @Override public synchronized boolean containsKey(ResourceLocation key) { return byName.containsKey(key); }
    /** The value's numeric id, -1 if it isn't registered. */
    public synchronized int idOf(Object value) { ResourceLocation k = byValue.get(value); return k == null ? -1 : ids.get(k); }
    /** The value with that numeric id, null if none. */
    public synchronized V byId(int id) { return id >= 0 && id < idNames.size() ? byName.get(idNames.get(id)) : null; }
    /** The registry's own name, e.g. minecraft:items. */
    public String registryName() { return name.toString(); }
    /** Every name in the order of its numeric id. */
    public synchronized List<String> idNames() { return idNames.stream().map(ResourceLocation::toString).toList(); }
    /** The world's or, for a client, the server's ids (Forge 1.12.2's registry snapshot). Names only this side has come after them. Returns how many changed. */
    public synchronized int useIds(List<String> theirs) {
        var before = new HashMap<>(ids);
        var order = new java.util.LinkedHashSet<ResourceLocation>();
        for (String name : theirs) order.add(new ResourceLocation(name));
        order.addAll(idNames);
        idNames.clear(); ids.clear();
        for (ResourceLocation name : order) { ids.put(name, idNames.size()); idNames.add(name); }
        if (!callbacks.isEmpty()) { // what they keep by id is out of date
            for (Object c : callbacks) if (c instanceof ClearCallback clear) clear.onClear(this, null);
            for (ResourceLocation name : idNames) if (byName.get(name) != null) added(byName.get(name), null);
        }
        return (int) before.entrySet().stream().filter(e -> !e.getValue().equals(ids.get(e.getKey()))).count();
    }
    @Override public synchronized boolean containsValue(IForgeRegistryEntry value) { return byValue.containsKey(value); }
    /** Unknown names return null. (1.12.2 returned a default for some registries, e.g. air for blocks; vanilla content isn't bridged yet.) */
    @Override public synchronized IForgeRegistryEntry getValue(ResourceLocation key) { return byName.get(key); }
    @Override public synchronized ResourceLocation getKey(IForgeRegistryEntry value) { return byValue.get(value); }
    @Override public synchronized Set getKeys() { return Collections.unmodifiableSet(new LinkedHashSet<>(byName.keySet())); }
    @Override public synchronized List getValues() { return List.copyOf(byName.values()); }
    @Override public synchronized Collection getValuesCollection() { return List.copyOf(byName.values()); }
    @Override public synchronized Set getEntries() { return Collections.unmodifiableSet(new LinkedHashSet<>(byName.entrySet())); }
    @Override public synchronized Iterator iterator() { return List.copyOf(byName.values()).iterator(); }

    private final Map<ResourceLocation, Object> slaveMaps = new HashMap<>();
    @Override public Object getSlaveMap(ResourceLocation slaveMapName, Class type) { return slaveMaps.get(slaveMapName); }
    @Override public void setSlaveMap(ResourceLocation slaveMapName, Object map) { slaveMaps.put(slaveMapName, map); }

    private List<Object> callbacks = List.of();
    /** A mod's own registry callbacks (RegistryBuilder.addCallback). The registry manager they are given is null: there are no staged registries here. */
    public void setCallbacks(List<Object> callbacks) {
        this.callbacks = List.copyOf(callbacks);
        for (Object c : callbacks) if (c instanceof CreateCallback create) create.onCreate(this, null);
    }
    private void added(V v, V old) {
        onAdd.accept(v);
        for (Object c : callbacks) if (c instanceof AddCallback add) add.onAdd(this, null, idOf(v), v, old);
    }

    @Override public synchronized void clear() { checkMutable(); byName.clear(); byValue.clear(); owners.clear(); }

    @Override
    public synchronized IForgeRegistryEntry remove(ResourceLocation key) {
        checkMutable();
        V v = byName.remove(key);
        if (v != null) byValue.remove(v);
        owners.remove(key);
        return v;
    }

    @Override public boolean isLocked() { return frozenBy != null; }

    private void checkMutable() {
        if (frozenBy != null) throw new IllegalStateException("registry " + name + " is frozen (" + frozenBy + ")");
    }

    // ---- Legacy Mods Compat internals (not 1.12.2 API)

    /** The mod that registered this name (the active mod at registration time). */
    public synchronized String ownerOf(ResourceLocation key) { return owners.get(key); }

    /** Snapshot for Tier 3, freezing the registry. {@code reason} appears in late-registration errors. */
    public synchronized Map<ResourceLocation, V> freeze(String reason) {
        frozenBy = reason;
        return Collections.unmodifiableMap(new LinkedHashMap<>(byName));
    }

    /** Tests only. */
    public synchronized void resetForTests() { frozenBy = null; byName.clear(); byValue.clear(); owners.clear(); }

    /**
     * 1.12.2's GameData.checkPrefix: a bare name gets the ACTIVE mod's id as namespace ("minecraft" when
     * no mod is active). An explicit different prefix is kept, with the same warning 1.12.2 gave.
     */
    public static ResourceLocation checkPrefix(String name) {
        int i = name.lastIndexOf(':');
        String oldPrefix = i == -1 ? "" : name.substring(0, i).toLowerCase(Locale.ROOT);
        String path = i == -1 ? name : name.substring(i + 1);
        ModContainer mc = Loader.instance().activeModContainer();
        String prefix = mc == null ? "minecraft" : mc.getModId().toLowerCase(Locale.ROOT);
        if (!oldPrefix.isEmpty() && !oldPrefix.equals(prefix)) {
            LOG.warn("Potentially Dangerous alternative prefix `" + oldPrefix + "` for name `" + path + "`, expected `" + prefix
                    + "`. This could be a intended override, but in most cases indicates a broken mod.");
            prefix = oldPrefix;
        }
        return new ResourceLocation(prefix, path);
    }
}
