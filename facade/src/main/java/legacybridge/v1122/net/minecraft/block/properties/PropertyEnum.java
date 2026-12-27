// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraft.block.properties;

import legacybridge.v1122.net.minecraft.util.IStringSerializable;

/** Enum-valued property; each constant's IStringSerializable name must be unique. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PropertyEnum<T extends Enum<T> & IStringSerializable> extends PropertyHelper<T> {
    private final com.google.common.collect.ImmutableSet<T> allowedValues;
    private final java.util.Map<String, T> nameToValue = new java.util.HashMap<>();

    protected PropertyEnum(String name, Class<T> valueClass, java.util.Collection<T> allowedValues) {
        super(name, valueClass);
        this.allowedValues = com.google.common.collect.ImmutableSet.copyOf(allowedValues);
        for (T t : allowedValues) {
            String s = t.func_176610_l();
            if (nameToValue.containsKey(s)) throw new IllegalArgumentException("Multiple values have the same name '" + s + "'");
            nameToValue.put(s, t);
        }
    }

    public java.util.Collection<T> func_177700_c() { return allowedValues; }

    public com.google.common.base.Optional<T> func_185929_b(String value) { return com.google.common.base.Optional.fromNullable(nameToValue.get(value)); }

    public String func_177702_a(T value) { return value.func_176610_l(); }

    public boolean equals(Object o) {
        return this == o || o instanceof PropertyEnum<?> p && super.equals(o) && allowedValues.equals(p.allowedValues) && nameToValue.equals(p.nameToValue);
    }

    public int hashCode() { return 31 * (31 * super.hashCode() + allowedValues.hashCode()) + nameToValue.hashCode(); }

    /** create(name, class): every constant */
    public static <T extends Enum<T> & IStringSerializable> PropertyEnum<T> func_177709_a(String name, Class<T> clazz) {
        return func_177708_a(name, clazz, com.google.common.base.Predicates.alwaysTrue());
    }

    /** create(name, class, filter) */
    public static <T extends Enum<T> & IStringSerializable> PropertyEnum<T> func_177708_a(String name, Class<T> clazz, com.google.common.base.Predicate<T> filter) {
        return func_177707_a(name, clazz, com.google.common.collect.Collections2.filter(java.util.Arrays.asList(clazz.getEnumConstants()), filter));
    }

    /** create(name, class, values...) */
    public static <T extends Enum<T> & IStringSerializable> PropertyEnum<T> func_177706_a(String name, Class<T> clazz, T... values) {
        return func_177707_a(name, clazz, java.util.Arrays.asList(values));
    }

    /** create(name, class, values) */
    public static <T extends Enum<T> & IStringSerializable> PropertyEnum<T> func_177707_a(String name, Class<T> clazz, java.util.Collection<T> values) {
        return new PropertyEnum<>(name, clazz, values);
    }
}
