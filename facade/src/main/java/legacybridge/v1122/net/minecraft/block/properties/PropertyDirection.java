// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraft.block.properties;

import legacybridge.v1122.net.minecraft.util.EnumFacing;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PropertyDirection extends PropertyEnum<EnumFacing> {
    protected PropertyDirection(String name, java.util.Collection<EnumFacing> values) { super(name, EnumFacing.class, values); }

    /** create(name): all six faces */
    public static PropertyDirection func_177714_a(java.lang.String p0) { return func_177712_a(p0, com.google.common.base.Predicates.alwaysTrue()); }

    /** create(name, filter) */
    public static PropertyDirection func_177712_a(String name, com.google.common.base.Predicate<EnumFacing> filter) {
        return func_177713_a(name, com.google.common.collect.Collections2.filter(java.util.Arrays.asList(EnumFacing.values()), filter));
    }

    /** create(name, values) */
    public static PropertyDirection func_177713_a(String name, java.util.Collection<EnumFacing> values) { return new PropertyDirection(name, values); }
}
