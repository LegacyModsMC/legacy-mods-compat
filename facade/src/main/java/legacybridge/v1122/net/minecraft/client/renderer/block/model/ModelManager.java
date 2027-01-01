package legacybridge.v1122.net.minecraft.client.renderer.block.model;

public class ModelManager implements legacybridge.v1122.net.minecraft.client.resources.IResourceManagerReloadListener {
    /** Models the mods baked in code (Forge's ModelBakeEvent registry, filled by the backend), by model resource location text. */
    private final java.util.Map<String, IBakedModel> baked = new java.util.concurrent.ConcurrentHashMap<>();
    public java.util.Map<String, IBakedModel> legacyBridgeBaked() { return baked; }
    /** getModel: a model its mod baked, else its JSON files' (a Forge block state with textures: Tinkers' item frames), else the missing model */
    public IBakedModel func_174953_a(ModelResourceLocation p0) {
        IBakedModel m = p0 == null ? null : baked.get(p0.toString());
        if (m == null && p0 != null) m = legacybridge.facade.client.LegacyJsonModel.variant(p0);
        return m != null ? m : MISSING;
    }
    /** getMissingModel. the purple and black cube, as 1.12.2 */
    public IBakedModel func_174951_a() { return MISSING; }
    public static final ModelManager LEGACY_BRIDGE = new ModelManager();
    private static final IBakedModel MISSING = legacybridge.facade.client.LegacyMissingModel.CUBE;
    protected ModelManager() {}
    public legacybridge.v1122.net.minecraft.client.renderer.BlockModelShapes func_174954_c() { return legacybridge.v1122.net.minecraft.client.renderer.BlockModelShapes.LEGACY_BRIDGE; }
}
