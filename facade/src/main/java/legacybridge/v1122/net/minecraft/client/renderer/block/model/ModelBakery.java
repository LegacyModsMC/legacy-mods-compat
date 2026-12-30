package legacybridge.v1122.net.minecraft.client.renderer.block.model;

/** 1.12.2's model bakery, as far as mods register with it (D20): the extra item variants a mesh definition may pick. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelBakery {
    private static final java.util.Map<legacybridge.v1122.net.minecraft.item.Item, java.util.Set<legacybridge.v1122.net.minecraft.util.ResourceLocation>> ITEM_VARIANTS = new java.util.concurrent.ConcurrentHashMap<>();

    /** registerItemVariants */
    public static void registerItemVariants(legacybridge.v1122.net.minecraft.item.Item item, legacybridge.v1122.net.minecraft.util.ResourceLocation[] variants) {
        if (item == null || variants == null) return;
        var set = ITEM_VARIANTS.computeIfAbsent(item, k -> java.util.concurrent.ConcurrentHashMap.newKeySet());
        for (var v : variants) if (v != null) set.add(v);
    }

    public static java.util.Map<legacybridge.v1122.net.minecraft.item.Item, java.util.Set<legacybridge.v1122.net.minecraft.util.ResourceLocation>> legacyBridgeItemVariants() { return ITEM_VARIANTS; }

    protected ModelBakery() {}
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation field_177604_a = new legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation("builtin/missing", "missing");
    public legacybridge.v1122.net.minecraft.client.resources.IResourceManager field_177598_f;
    public legacybridge.v1122.net.minecraft.client.renderer.BlockModelShapes field_177610_k;
    /** getVariantNames: the variants its mod registered, else the item's own name, as 1.12.2 */
    public java.util.List func_177596_a(legacybridge.v1122.net.minecraft.item.Item item) {
        var names = new java.util.ArrayList<String>();
        var set = ITEM_VARIANTS.get(item);
        var byMeta = legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.legacyBridgeItemModels().get(item); // Forge counts these as variants too
        if (set != null) for (var rl : set) names.add(rl.toString());
        if (byMeta != null) for (var rl : byMeta.values()) if (!names.contains(rl.toString())) names.add(rl.toString());
        if (!names.isEmpty()) return names;
        if (item.getRegistryName() != null) names.add(item.getRegistryName().toString());
        return names;
    }
}
