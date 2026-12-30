package legacybridge.v1122.net.minecraft.client.renderer.block.model;

/** One look of a blockstate file: which model, how it is turned, how often it is picked. */
public class Variant implements legacybridge.v1122.net.minecraftforge.client.model.ISmartVariant {
    private final legacybridge.v1122.net.minecraft.util.ResourceLocation model;
    private final ModelRotation rotation;
    private final boolean uvLock;
    private final int weight;
    public Variant(legacybridge.v1122.net.minecraft.util.ResourceLocation model, ModelRotation rotation, boolean uvLock, int weight) { this.model = model; this.rotation = rotation; this.uvLock = uvLock; this.weight = weight; }
    /** getModelLocation, getRotation, isUvLock, getWeight */
    public legacybridge.v1122.net.minecraft.util.ResourceLocation func_188046_a() { return model; }
    public ModelRotation func_188048_b() { return rotation; }
    public boolean func_188049_c() { return uvLock; }
    public int func_188047_d() { return weight; }
    public legacybridge.v1122.net.minecraftforge.common.model.IModelState getState() { return rotation; }
    public legacybridge.v1122.net.minecraftforge.client.model.IModel process(legacybridge.v1122.net.minecraftforge.client.model.IModel base) { return base.uvlock(uvLock); }
}
