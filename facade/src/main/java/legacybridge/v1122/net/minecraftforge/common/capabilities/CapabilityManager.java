package legacybridge.v1122.net.minecraftforge.common.capabilities;

/**
 * Forge 1.12.2's capability registry. Keyed by the interface's class name, interned, in {@code providers} as Forge did
 * (BuildCraft reads that field by reflection). {@code @CapabilityInject} members are filled when their capability
 * registers (LegacyLifecycle sets them up before preInit).
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public enum CapabilityManager {
    INSTANCE;
    private final java.util.IdentityHashMap<String, Capability<?>> providers = new java.util.IdentityHashMap<>();
    private final java.util.IdentityHashMap<String, java.util.List<java.util.function.Consumer<Capability<?>>>> callbacks = new java.util.IdentityHashMap<>();

    public <T> void register(Class<T> type, Capability.IStorage<T> storage, java.util.concurrent.Callable<? extends T> factory) {
        String name = type.getName().intern();
        Capability<T> cap;
        java.util.List<java.util.function.Consumer<Capability<?>>> waiting;
        synchronized (this) {
            if (providers.containsKey(name)) throw new IllegalArgumentException("Can not register a capability implementation multiple times: " + name);
            cap = new Capability<>(name, storage, factory);
            providers.put(name, cap);
            waiting = callbacks.remove(name);
        }
        if (waiting != null) for (var c : waiting) c.accept(cap);
    }

    /** register with an implementation class (deprecated in 1.12.2, still used) */
    public <T> void register(Class<T> type, Capability.IStorage<T> storage, Class<? extends T> impl) {
        register(type, storage, () -> impl.getDeclaredConstructor().newInstance());
    }

    /** Bridge: Forge's own capabilities (fluids, items, energy), made on first use. */
    public synchronized <T> Capability<T> legacyBridgeBuiltIn(Class<T> type, Capability.IStorage<T> storage, java.util.concurrent.Callable<? extends T> factory) {
        Capability<?> cap = providers.get(type.getName().intern());
        if (cap == null) { register(type, storage, factory); cap = providers.get(type.getName().intern()); }
        return (Capability<T>) cap;
    }

    /** Bridge (for @CapabilityInject): run when the capability for that type registers, at once if it has. */
    public void whenRegistered(Class<?> type, java.util.function.Consumer<Capability<?>> then) {
        String name = type.getName().intern();
        Capability<?> cap;
        synchronized (this) {
            cap = providers.get(name);
            if (cap == null) { callbacks.computeIfAbsent(name, k -> new java.util.ArrayList<>()).add(then); return; }
        }
        then.accept(cap);
    }
}
