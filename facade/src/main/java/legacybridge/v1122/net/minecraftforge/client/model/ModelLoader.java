// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.client.model;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelLoader extends legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelBakery {
    private static final java.util.Map<legacybridge.v1122.net.minecraft.block.Block, legacybridge.v1122.net.minecraft.client.renderer.block.statemap.IStateMapper> STATE_MAPPERS = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Map<legacybridge.v1122.net.minecraft.item.Item, java.util.Map<Integer, legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation>> ITEM_MODELS = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Map<legacybridge.v1122.net.minecraft.item.Item, legacybridge.v1122.net.minecraft.client.renderer.ItemMeshDefinition> MESHES = new java.util.concurrent.ConcurrentHashMap<>();
    /** What the mods registered (D20), for the bridge's client assets. */
    public static java.util.Map<legacybridge.v1122.net.minecraft.block.Block, legacybridge.v1122.net.minecraft.client.renderer.block.statemap.IStateMapper> legacyBridgeStateMappers() { return STATE_MAPPERS; }
    public static java.util.Map<legacybridge.v1122.net.minecraft.item.Item, java.util.Map<Integer, legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation>> legacyBridgeItemModels() { return ITEM_MODELS; }
    public static java.util.Map<legacybridge.v1122.net.minecraft.item.Item, legacybridge.v1122.net.minecraft.client.renderer.ItemMeshDefinition> legacyBridgeMeshes() { return MESHES; }
    public static void setCustomStateMapper(legacybridge.v1122.net.minecraft.block.Block block, legacybridge.v1122.net.minecraft.client.renderer.block.statemap.IStateMapper mapper) { if (block != null && mapper != null) STATE_MAPPERS.put(block, mapper); } // null while StateMap.Builder is a stub
    public static void setCustomModelResourceLocation(legacybridge.v1122.net.minecraft.item.Item item, int meta, legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation model) {
        if (item != null && model != null) ITEM_MODELS.computeIfAbsent(item, k -> new java.util.concurrent.ConcurrentHashMap<>()).put(meta, model);
    }
    public static void setCustomMeshDefinition(legacybridge.v1122.net.minecraft.item.Item item, legacybridge.v1122.net.minecraft.client.renderer.ItemMeshDefinition mesh) { if (item != null && mesh != null) MESHES.put(item, mesh); }
    protected ModelLoader() {}
    /** Forge's loader instance, as far as mods look at it (CodeChickenLib's CCBlockStateLoader reads its resource manager, shapes and loadingExceptions by reflection). */
    private static final ModelLoader LEGACY_BRIDGE = new ModelLoader();
    private final java.util.Map<Object, Exception> loadingExceptions = new java.util.HashMap<>();
    static {
        LEGACY_BRIDGE.field_177610_k = legacybridge.v1122.net.minecraft.client.renderer.BlockModelShapes.LEGACY_BRIDGE;
    }
    /** Forge's bridge between the game's model manager and its ModelLoader. */
    public static final class VanillaLoader {
        public static final VanillaLoader INSTANCE = new VanillaLoader();
        private VanillaLoader() {}
        public ModelLoader getLoader() {
            LEGACY_BRIDGE.field_177598_f = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_110442_L();
            return LEGACY_BRIDGE;
        }
    }

    public static class White extends legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite {
        // shortcut: vanilla white concrete stands in for Forge's pure-white sprite (slightly grey tint), upgrade by shipping a white texture in the atlas
        public static legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.White INSTANCE = new White();
        public static legacybridge.v1122.net.minecraft.util.ResourceLocation LOCATION = new legacybridge.v1122.net.minecraft.util.ResourceLocation("white");
        protected White() { super("minecraft:block/white_concrete"); }
    }
    // ---- added by tools/stubgen --merge
    public static java.util.function.Function defaultTextureGetter() { return location -> legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147117_R().func_110572_b(location.toString()); }
    /** Forge's body: an explicit "#variant" wins, otherwise the item's "inventory" variant. */
    public static legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation getInventoryVariant(java.lang.String p0) {
        return p0.contains("#") ? new legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation(p0)
            : new legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation(p0, "inventory");
    }
}
