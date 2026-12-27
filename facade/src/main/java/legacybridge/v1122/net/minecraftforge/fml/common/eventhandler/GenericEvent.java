// Started as a GENERATED STUB (tools/stubgen); hand-implemented.
package legacybridge.v1122.net.minecraftforge.fml.common.eventhandler;

/** Event carrying a type argument (e.g. RegistryEvent.Register<Block>); listeners filter on it. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GenericEvent<T> extends Event implements IGenericEvent {
    private final java.lang.reflect.Type type;

    public GenericEvent(java.lang.reflect.Type type) { this.type = type; }

    public java.lang.reflect.Type getGenericType() { return type; }

    protected GenericEvent() { this(null); }
}
