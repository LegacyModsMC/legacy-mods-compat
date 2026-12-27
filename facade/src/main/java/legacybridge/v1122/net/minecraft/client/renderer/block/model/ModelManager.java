// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer.block.model;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelManager implements legacybridge.v1122.net.minecraft.client.resources.IResourceManagerReloadListener {
    /** Models the mods baked in code (Forge's ModelBakeEvent registry, filled by the backend), by model resource location text. */
    private final java.util.Map<String, IBakedModel> baked = new java.util.concurrent.ConcurrentHashMap<>();
    public java.util.Map<String, IBakedModel> legacyBridgeBaked() { return baked; }
    /** getModel: a model its mod baked, else its JSON files' (a Forge block state with textures: Tinkers' item frames), else the missing model */
    public legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel func_174953_a(legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation p0) {
        IBakedModel m = p0 == null ? null : baked.get(p0.toString());
        if (m == null && p0 != null) m = legacybridge.facade.client.LegacyJsonModel.variant(p0);
        return m != null ? m : MISSING;
    }
    /** getMissingModel. the purple and black cube, as 1.12.2 */
    public legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel func_174951_a() { return MISSING; }
    public static final ModelManager LEGACY_BRIDGE = new ModelManager();
    private static final IBakedModel MISSING = legacybridge.facade.client.LegacyMissingModel.CUBE;
    protected ModelManager() {}
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.client.renderer.BlockModelShapes func_174954_c() { return legacybridge.v1122.net.minecraft.client.renderer.BlockModelShapes.LEGACY_BRIDGE; }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.client.renderer.texture.TextureMap func_174952_b() {
        legacybridge.facade.Stub.hit("ModelManager.func_174952_b()Lnet/minecraft/client/renderer/texture/TextureMap;");
        return null;
    }
}
