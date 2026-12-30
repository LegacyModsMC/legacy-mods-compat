package legacybridge.v1122.net.minecraft.client.renderer.block.model;

/** A read blockstate file: its variants by name. shortcut: a file made of parts ("multipart") only says so; add the parts when a mod draws from them. */
public class ModelBlockDefinition {
    private final java.util.Map<String, VariantList> variants = new java.util.HashMap<>();
    private final Object parts;
    public ModelBlockDefinition(java.util.Map variants, legacybridge.v1122.net.minecraft.client.renderer.block.model.multipart.Multipart parts) { this.variants.putAll(variants); this.parts = parts; }
    /** Several files as one, the later winning; as 1.12.2, one with parts takes the place of all before it. */
    public ModelBlockDefinition(java.util.List files) {
        Object last = null;
        for (Object o : files) {
            var d = (ModelBlockDefinition) o;
            if (d.func_188002_b()) { variants.clear(); last = d.parts; }
            variants.putAll(d.variants);
        }
        parts = last;
    }
    /** getVariant: throws when the file has none of that name */
    public VariantList func_188004_c(String name) {
        var v = variants.get(name);
        if (v == null) throw new MissingVariantException();
        return v;
    }
    /** hasMultipartData */
    public boolean func_188002_b() { return parts != null; }
    public class MissingVariantException extends RuntimeException {}
}
