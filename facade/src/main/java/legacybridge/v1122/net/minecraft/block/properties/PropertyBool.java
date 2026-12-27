// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraft.block.properties;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PropertyBool extends PropertyHelper<Boolean> {
    private final com.google.common.collect.ImmutableSet<Boolean> allowedValues = com.google.common.collect.ImmutableSet.of(true, false);

    protected PropertyBool(java.lang.String p0) { super(p0, Boolean.class); }

    /** create */
    public static PropertyBool func_177716_a(java.lang.String p0) { return new PropertyBool(p0); }

    public java.util.Collection<Boolean> func_177700_c() { return allowedValues; }

    public com.google.common.base.Optional<Boolean> func_185929_b(String value) {
        return "true".equals(value) || "false".equals(value) ? com.google.common.base.Optional.of(Boolean.valueOf(value)) : com.google.common.base.Optional.absent();
    }

    public String func_177702_a(Boolean value) { return value.toString(); }

    public boolean equals(Object o) {
        return this == o || o instanceof PropertyBool p && super.equals(o) && allowedValues.equals(p.allowedValues);
    }

    public int hashCode() { return 31 * super.hashCode() + allowedValues.hashCode(); }
}
