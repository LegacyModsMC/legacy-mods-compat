package legacybridge.v1122.net.minecraft.client.renderer.block.statemap;

/**
 * 1.12.2's table of each block's state to model-location mappings. The bridge keeps its mappers in ModelLoader (setCustomStateMapper) and builds
 * the looks from them itself, so this table reports no locations: mods that walk it (CodeChickenLib's CCBlockStateLoader) find nothing to load.
 * shortcut: empty, until a mod loads its own blockstate files through CodeChickenLib (EnderStorage); then answer from ModelLoader's mappers.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockStateMapper {
    public static final BlockStateMapper LEGACY_BRIDGE = new BlockStateMapper();
    /** getBlockstateLocations */
    public java.util.Set func_188182_a(legacybridge.v1122.net.minecraft.block.Block block) { return java.util.Set.of(); }
    /** getVariants */
    public java.util.Map func_188181_b(legacybridge.v1122.net.minecraft.block.Block block) { return java.util.Map.of(); }
    protected BlockStateMapper() {}
}
