package legacybridge.facade.vanilla;

import legacybridge.v1122.net.minecraft.block.properties.PropertyHelper;

import java.util.Collection;
import java.util.List;

/**
 * A vanilla block-state property whose facade constant doesn't exist (no target mod names it, e.g.
 * BlockStone.VARIANT) or that vanilla never held in a constant (flowers). Same name and value names
 * as vanilla, so states and metadata match; values are their serialized names.
 */
final class VanillaStringProperty extends PropertyHelper<String> {
    private final List<String> values;

    VanillaStringProperty(String name, List<String> values) {
        super(name, String.class);
        this.values = List.copyOf(values);
    }

    @Override public Collection<String> func_177700_c() { return values; }
    @Override public String func_177702_a(String value) { return value; }
    @Override public com.google.common.base.Optional<String> func_185929_b(String value) {
        return values.contains(value) ? com.google.common.base.Optional.of(value) : com.google.common.base.Optional.absent();
    }
}
