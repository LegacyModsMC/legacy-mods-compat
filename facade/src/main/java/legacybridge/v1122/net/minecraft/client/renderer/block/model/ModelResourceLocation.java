package legacybridge.v1122.net.minecraft.client.renderer.block.model;

/** 1.12.2's model location: a resource location plus a variant ("ic2:te#type=generator", "minecraft:stone#inventory"). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelResourceLocation extends legacybridge.v1122.net.minecraft.util.ResourceLocation {
    private final String field_177519_c; // variant

    public ModelResourceLocation(String s) {
        this(s.contains("#") ? s.substring(0, s.indexOf('#')) : s, s.contains("#") ? s.substring(s.indexOf('#') + 1) : "normal");
    }
    public ModelResourceLocation(legacybridge.v1122.net.minecraft.util.ResourceLocation rl, String variant) { this(rl.toString(), variant); }
    public ModelResourceLocation(String location, String variant) {
        super(location);
        field_177519_c = (variant == null || variant.isEmpty() ? "normal" : variant).toLowerCase(java.util.Locale.ROOT);
    }

    /** getVariant */
    public String func_177518_c() { return field_177519_c; }

    @Override public boolean equals(Object o) { return o instanceof ModelResourceLocation m && super.equals(o) && field_177519_c.equals(m.field_177519_c); }
    @Override public int hashCode() { return 31 * super.hashCode() + field_177519_c.hashCode(); }
    @Override public String toString() { return super.toString() + "#" + field_177519_c; }
}
