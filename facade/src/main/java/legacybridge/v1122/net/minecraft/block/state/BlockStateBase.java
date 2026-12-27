// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics.
package legacybridge.v1122.net.minecraft.block.state;

import legacybridge.v1122.net.minecraft.block.properties.IProperty;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class BlockStateBase implements legacybridge.v1122.net.minecraft.block.state.IBlockState {
    /** cycleProperty: the next allowed value, wrapping round. */
    public <T extends Comparable<T>> IBlockState func_177231_a(IProperty<T> property) {
        return func_177226_a(property, cyclePropertyValue(property.func_177700_c(), (T) func_177229_b(property)));
    }

    protected static <T> T cyclePropertyValue(java.util.Collection<T> values, T current) {
        java.util.Iterator<T> it = values.iterator();
        while (it.hasNext()) {
            if (it.next().equals(current)) return it.hasNext() ? it.next() : values.iterator().next();
        }
        return it.next();
    }

    /** e.g. "compactsolars:compact_solar_block[type=low_voltage]", as in 1.12.2. */
    public java.lang.String toString() {
        StringBuilder sb = new StringBuilder();
        var block = func_177230_c();
        sb.append(block == null ? null : block.getRegistryName());
        com.google.common.collect.ImmutableMap<IProperty, Comparable> props = func_177228_b();
        if (!props.isEmpty()) {
            sb.append('[');
            boolean first = true;
            for (var e : props.entrySet()) {
                if (!first) sb.append(',');
                first = false;
                sb.append(e.getKey().func_177701_a()).append('=').append(e.getKey().func_177702_a(e.getValue()));
            }
            sb.append(']');
        }
        return sb.toString();
    }

    protected BlockStateBase() {}
}
