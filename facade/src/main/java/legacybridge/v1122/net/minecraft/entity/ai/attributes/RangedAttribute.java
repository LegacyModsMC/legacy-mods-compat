// Hand-written to 1.12.2's RangedAttribute (BaseAttribute folded in): a named attribute with a default and a range.
package legacybridge.v1122.net.minecraft.entity.ai.attributes;

public class RangedAttribute extends BaseAttribute implements IAttribute {
    private final IAttribute parent;
    private final String name;
    private final double defaultValue, minimumValue, maximumValue;
    private String description;
    private boolean shouldWatch;

    public RangedAttribute(IAttribute parent, String name, double defaultValue, double minimumValue, double maximumValue) {
        if (minimumValue > maximumValue) throw new IllegalArgumentException("Minimum value cannot be bigger than maximum value!");
        if (defaultValue < minimumValue) throw new IllegalArgumentException("Default value cannot be lower than minimum value!");
        if (defaultValue > maximumValue) throw new IllegalArgumentException("Default value cannot be bigger than maximum value!");
        this.parent = parent; this.name = name; this.defaultValue = defaultValue;
        this.minimumValue = minimumValue; this.maximumValue = maximumValue;
    }

    /** setDescription */
    public RangedAttribute func_111117_a(String description) { this.description = description; return this; }
    /** getDescription */
    public String func_111116_f() { return description; }
    /** setShouldWatch */
    public RangedAttribute func_111112_a(boolean watch) { this.shouldWatch = watch; return this; }
    /** getShouldWatch */
    public boolean func_111111_c() { return shouldWatch; }
    /** getName */
    @Override public String func_111108_a() { return name; }
    /** getDefaultValue */
    @Override public double func_111110_b() { return defaultValue; }
    /** clampValue */
    public double func_111109_a(double value) { return Math.max(minimumValue, Math.min(maximumValue, value)); }
    /** getParent */
    public IAttribute func_180372_d() { return parent; }
    @Override public int hashCode() { return name.hashCode(); }
    @Override public boolean equals(Object o) { return o instanceof IAttribute a && name.equals(a.func_111108_a()); }
}
