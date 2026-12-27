// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraft.block.properties;

/** Base property: a name and a value class. Equality is by name and value class, as in 1.12.2. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class PropertyHelper<T extends java.lang.Comparable<T>> implements IProperty<T> {
    private final Class<T> valueClass;
    private final String name;

    protected PropertyHelper(java.lang.String p0, java.lang.Class<T> p1) { this.valueClass = p1; this.name = p0; }

    public java.lang.String func_177701_a() { return name; }
    public java.lang.Class<T> func_177699_b() { return valueClass; }

    public String toString() {
        return com.google.common.base.MoreObjects.toStringHelper(this).add("name", name).add("clazz", valueClass)
                .add("values", func_177700_c()).toString();
    }

    public boolean equals(Object o) {
        if (this == o) return true;
        return o instanceof PropertyHelper<?> p && valueClass.equals(p.valueClass) && name.equals(p.name);
    }

    public int hashCode() { return 31 * valueClass.hashCode() + name.hashCode(); }
}
