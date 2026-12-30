// Forge 1.12.2's state from a table (hand-written).
package legacybridge.v1122.net.minecraftforge.client.model;

import java.util.Map;
import java.util.Optional;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public final class SimpleModelState implements legacybridge.v1122.net.minecraftforge.common.model.IModelState {
    private final Map map;
    private final Optional def;
    public SimpleModelState(com.google.common.collect.ImmutableMap map) { this(map, Optional.empty()); }
    public SimpleModelState(com.google.common.collect.ImmutableMap map, Optional def) { this.map = map; this.def = def; }
    @Override public Optional apply(Optional part) { return part.isPresent() ? Optional.ofNullable(map.get(part.get())) : def; }
}
