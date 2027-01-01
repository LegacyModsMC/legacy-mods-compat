package legacybridge.v1122.net.minecraftforge.client.model;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.client.renderer.ItemMeshDefinition;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation;
import legacybridge.v1122.net.minecraft.client.renderer.block.statemap.IStateMapper;
import legacybridge.v1122.net.minecraft.item.Item;

public class ModelLoader extends legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelBakery {
    private static final Map<Block, IStateMapper> STATE_MAPPERS = new ConcurrentHashMap<>();
    private static final Map<Item, Map<Integer, ModelResourceLocation>> ITEM_MODELS = new ConcurrentHashMap<>();
    private static final Map<Item, ItemMeshDefinition> MESHES = new ConcurrentHashMap<>();
    /** What the mods registered (D20), for the bridge's client assets. */
    public static Map<Block, IStateMapper> legacyBridgeStateMappers() { return STATE_MAPPERS; }
    public static Map<Item, Map<Integer, ModelResourceLocation>> legacyBridgeItemModels() { return ITEM_MODELS; }
    public static Map<Item, ItemMeshDefinition> legacyBridgeMeshes() { return MESHES; }
    public static void setCustomStateMapper(Block block, IStateMapper mapper) { if (block != null && mapper != null) STATE_MAPPERS.put(block, mapper); } // null while StateMap.Builder is a stub
    public static void setCustomModelResourceLocation(Item item, int meta, ModelResourceLocation model) {
        if (item != null && model != null) ITEM_MODELS.computeIfAbsent(item, k -> new ConcurrentHashMap<>()).put(meta, model);
    }
    public static void setCustomMeshDefinition(Item item, ItemMeshDefinition mesh) { if (item != null && mesh != null) MESHES.put(item, mesh); }
    protected ModelLoader() {}
    /** Forge's loader instance, as far as mods look at it (CodeChickenLib's CCBlockStateLoader reads its resource manager, shapes and loadingExceptions by reflection). */
    private static final ModelLoader LEGACY_BRIDGE = new ModelLoader();
    private final Map<Object, Exception> loadingExceptions = new java.util.HashMap<>();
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
        public static ModelLoader.White INSTANCE = new White();
        public static legacybridge.v1122.net.minecraft.util.ResourceLocation LOCATION = new legacybridge.v1122.net.minecraft.util.ResourceLocation("white");
        protected White() { super("minecraft:block/white_concrete"); }
    }
    public static java.util.function.Function defaultTextureGetter() { return location -> legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147117_R().func_110572_b(location.toString()); }
    /** Forge's body: an explicit "#variant" wins, otherwise the item's "inventory" variant. */
    public static ModelResourceLocation getInventoryVariant(String p0) {
        return p0.contains("#") ? new ModelResourceLocation(p0)
            : new ModelResourceLocation(p0, "inventory");
    }
}
