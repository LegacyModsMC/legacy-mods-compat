// Started as a GENERATED STUB (tools/stubgen); hand-implemented.
package legacybridge.v1122.net.minecraftforge.fml.common.eventhandler;

import java.lang.reflect.Type;

/** Event carrying a type argument (e.g. RegistryEvent.Register<Block>); listeners filter on it. */
public class GenericEvent<T> extends Event implements IGenericEvent {
    private final Type type;

    public GenericEvent(Type type) { this.type = type; }

    public Type getGenericType() { return type; }

    protected GenericEvent() { this(null); }
}
