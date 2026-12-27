package legacybridge.v1122.net.minecraftforge.event;

/** Forge 1.12.2's AttachCapabilitiesEvent: mods add capability providers to an entity, tile entity or stack. Generic on the object's base type, as the listeners filter on it. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class AttachCapabilitiesEvent<T> extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.GenericEvent {
    private final Object obj;
    private final java.util.Map<legacybridge.v1122.net.minecraft.util.ResourceLocation, legacybridge.v1122.net.minecraftforge.common.capabilities.ICapabilityProvider> caps = new java.util.LinkedHashMap<>();

    public AttachCapabilitiesEvent(Class<T> type, T obj) { super(type); this.obj = obj; }
    protected AttachCapabilitiesEvent() { super(null); this.obj = null; }

    public T getObject() { return (T) obj; }
    public void addCapability(legacybridge.v1122.net.minecraft.util.ResourceLocation key, legacybridge.v1122.net.minecraftforge.common.capabilities.ICapabilityProvider cap) {
        if (caps.containsKey(key)) throw new IllegalStateException("Duplicate Capability Key: " + key + " " + cap);
        caps.put(key, cap);
    }
    public java.util.Map<legacybridge.v1122.net.minecraft.util.ResourceLocation, legacybridge.v1122.net.minecraftforge.common.capabilities.ICapabilityProvider> getCapabilities() { return java.util.Collections.unmodifiableMap(caps); }
}
