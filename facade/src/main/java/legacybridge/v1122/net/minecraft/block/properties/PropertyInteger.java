// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraft.block.properties;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PropertyInteger extends PropertyHelper<Integer> {
    private final com.google.common.collect.ImmutableSet<Integer> allowedValues;

    protected PropertyInteger(String name, int min, int max) {
        super(name, Integer.class);
        if (min < 0) throw new IllegalArgumentException("Min value of " + name + " must be 0 or greater");
        if (max <= min) throw new IllegalArgumentException("Max value of " + name + " must be greater than min (" + min + ")");
        java.util.Set<Integer> s = new java.util.LinkedHashSet<>();
        for (int i = min; i <= max; i++) s.add(i);
        allowedValues = com.google.common.collect.ImmutableSet.copyOf(s);
    }

    /** create */
    public static PropertyInteger func_177719_a(String name, int min, int max) { return new PropertyInteger(name, min, max); }

    public java.util.Collection<Integer> func_177700_c() { return allowedValues; }

    public com.google.common.base.Optional<Integer> func_185929_b(String value) {
        try {
            Integer i = Integer.valueOf(value);
            return allowedValues.contains(i) ? com.google.common.base.Optional.of(i) : com.google.common.base.Optional.absent();
        } catch (NumberFormatException e) {
            return com.google.common.base.Optional.absent();
        }
    }

    public String func_177702_a(Integer value) { return value.toString(); }

    public boolean equals(Object o) {
        return this == o || o instanceof PropertyInteger p && super.equals(o) && allowedValues.equals(p.allowedValues);
    }

    public int hashCode() { return 31 * super.hashCode() + allowedValues.hashCode(); }
}
