// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.client.model;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelLoaderRegistry {
    /** registerLoader (D20): the loaders are asked for each model before the JSON files, as in 1.12.2 */
    public static void registerLoader(legacybridge.v1122.net.minecraftforge.client.model.ICustomModelLoader p0) { LOADERS.add(p0); }
    /** getModel: a mod loader's model (asked with the "models/" location, as Forge) if one accepts the location, else the JSON model file (LegacyJsonModel); null if neither */
    public static legacybridge.v1122.net.minecraftforge.client.model.IModel getModel(legacybridge.v1122.net.minecraft.util.ResourceLocation location) throws Exception {
        if (location instanceof legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation at) { // a block state file's variant; an item without one has its own file
            for (var l : LOADERS) if (l.accepts(at)) return l.loadModel(at);
            var variant = legacybridge.facade.client.LegacyVariantModel.load(at);
            if (variant != null) return variant;
            if (at.func_177518_c().equals("inventory")) return getModel(new legacybridge.v1122.net.minecraft.util.ResourceLocation(at.func_110624_b(), "item/" + at.func_110623_a()));
        }
        // Forge asked the loaders for the actual file location ("models/" + path): Tinkers' ".tmat" loader reads "<location>.json" itself
        var p = location.func_110623_a();
        var actual = p.startsWith("models/") || p.startsWith("builtin/") ? location : new legacybridge.v1122.net.minecraft.util.ResourceLocation(location.func_110624_b(), "models/" + p);
        var loader = legacyBridgeLoaderFor(actual);
        if (loader != null) return loader.loadModel(actual);
        return legacybridge.facade.client.LegacyJsonModel.load(location);
    }
    private static final java.util.List<legacybridge.v1122.net.minecraftforge.client.model.ICustomModelLoader> LOADERS = new java.util.concurrent.CopyOnWriteArrayList<>(java.util.List.of(new legacybridge.facade.client.LegacyVariantModel.MultiLayer(), new legacybridge.facade.client.LegacyBucketModel()));
    public static java.util.List<legacybridge.v1122.net.minecraftforge.client.model.ICustomModelLoader> legacyBridgeLoaders() { return LOADERS; }
    /** The registered loader that accepts a model location ("ic2:models/block/wiring/cable"), or null. */
    public static legacybridge.v1122.net.minecraftforge.client.model.ICustomModelLoader legacyBridgeLoaderFor(legacybridge.v1122.net.minecraft.util.ResourceLocation location) {
        for (var l : LOADERS) if (l.accepts(location)) return l;
        return null;
    }
    protected ModelLoaderRegistry() {}
    // ---- added by tools/stubgen --merge
    /** getMissingModel: the missing-texture cube, as 1.12.2 */
    public static legacybridge.v1122.net.minecraftforge.client.model.IModel getMissingModel() { return legacybridge.facade.client.LegacyMissingModel.INSTANCE; }
    // ---- added by tools/stubgen --merge
    /** getModelOrMissing: the model, or the missing-texture cube if it can't be loaded (Roost's chicken item bakes it). */
    public static legacybridge.v1122.net.minecraftforge.client.model.IModel getModelOrMissing(legacybridge.v1122.net.minecraft.util.ResourceLocation location) {
        try { var m = getModel(location); if (m != null) return m; } catch (Exception e) { /* missing below */ }
        return getMissingModel();
    }
    /** getModelOrLogError: as getModelOrMissing, logging why. */
    public static legacybridge.v1122.net.minecraftforge.client.model.IModel getModelOrLogError(legacybridge.v1122.net.minecraft.util.ResourceLocation location, java.lang.String error) {
        try { var m = getModel(location); if (m != null) return m; } catch (Exception e) { org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").warn("{} ({})", error, location, e); }
        return getMissingModel();
    }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraftforge.common.model.animation.IAnimationStateMachine loadASM(legacybridge.v1122.net.minecraft.util.ResourceLocation p0, com.google.common.collect.ImmutableMap p1) { return legacybridge.facade.client.LegacyArmature.machine(p0, p1); }
}
