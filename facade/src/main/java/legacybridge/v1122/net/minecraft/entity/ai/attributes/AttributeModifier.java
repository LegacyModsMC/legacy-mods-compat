// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2's AttributeModifier.
package legacybridge.v1122.net.minecraft.entity.ai.attributes;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class AttributeModifier {
    private final double field_111174_a; // amount
    private final int field_111175_b; // operation: 0 add, 1 multiply base, 2 multiply total
    private final String field_111173_c; // name
    private final java.util.UUID field_111172_d; // id
    private boolean field_111171_e = true; // isSaved

    public AttributeModifier(java.util.UUID id, String name, double amount, int operation) {
        if (name == null || name.isEmpty()) throw new IllegalArgumentException("Modifier name cannot be empty");
        if (operation < 0 || operation > 2) throw new IllegalArgumentException("Invalid operation");
        this.field_111172_d = id; this.field_111173_c = name; this.field_111174_a = amount; this.field_111175_b = operation;
    }

    /** A random id, as 1.12.2's MathHelper.getRandomUUID */
    public AttributeModifier(String name, double amount, int operation) {
        this(java.util.UUID.randomUUID(), name, amount, operation);
    }

    protected AttributeModifier() { this(java.util.UUID.randomUUID(), "legacybridge", 0, 0); }

    /** getID */
    public java.util.UUID func_111167_a() { return field_111172_d; }
    /** getName */
    public String func_111166_b() { return field_111173_c; }
    /** getOperation */
    public int func_111169_c() { return field_111175_b; }
    /** getAmount */
    public double func_111164_d() { return field_111174_a; }
    /** isSaved */
    public boolean func_111165_e() { return field_111171_e; }
    /** setSaved */
    public AttributeModifier func_111168_a(boolean saved) { field_111171_e = saved; return this; }

    @Override public boolean equals(Object o) { return o instanceof AttributeModifier m && field_111172_d.equals(m.field_111172_d); }
    @Override public int hashCode() { return field_111172_d.hashCode(); }
    @Override public String toString() { return "AttributeModifier{amount=" + field_111174_a + ", operation=" + field_111175_b + ", name='" + field_111173_c + "', id=" + field_111172_d + "}"; }
}
