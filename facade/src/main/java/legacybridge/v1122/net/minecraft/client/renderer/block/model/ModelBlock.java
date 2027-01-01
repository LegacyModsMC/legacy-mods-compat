package legacybridge.v1122.net.minecraft.client.renderer.block.model;

public class ModelBlock {
    /** deserialize. shortcut: only a model with the default display transforms comes back (the modern game holds items its own way); parse elements and display when a mod needs them */
    public static ModelBlock func_178307_a(java.io.Reader p0) { return new ModelBlock(); }
    /** getAllTransforms */
    public ItemCameraTransforms func_181682_g() { return ItemCameraTransforms.field_178357_a; }
    protected ModelBlock() {}
    public String field_178317_b;
}
