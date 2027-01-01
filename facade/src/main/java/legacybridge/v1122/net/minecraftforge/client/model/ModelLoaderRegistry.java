package legacybridge.v1122.net.minecraftforge.client.model;

import java.util.List;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;

public class ModelLoaderRegistry {
    /** registerLoader (D20): the loaders are asked for each model before the JSON files, as in 1.12.2 */
    public static void registerLoader(ICustomModelLoader p0) { LOADERS.add(p0); }
    /** getModel: a mod loader's model (asked with the "models/" location, as Forge) if one accepts the location, else the JSON model file (LegacyJsonModel); null if neither */
    public static IModel getModel(ResourceLocation location) throws Exception {
        if (location instanceof legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation at) { // a block state file's variant; an item without one has its own file
            for (var l : LOADERS) if (l.accepts(at)) return l.loadModel(at);
            var variant = legacybridge.facade.client.LegacyVariantModel.load(at);
            if (variant != null) return variant;
            if (at.func_177518_c().equals("inventory")) return getModel(new ResourceLocation(at.func_110624_b(), "item/" + at.func_110623_a()));
        }
        // Forge asked the loaders for the actual file location ("models/" + path): Tinkers' ".tmat" loader reads "<location>.json" itself
        var p = location.func_110623_a();
        var actual = p.startsWith("models/") || p.startsWith("builtin/") ? location : new ResourceLocation(location.func_110624_b(), "models/" + p);
        var loader = legacyBridgeLoaderFor(actual);
        if (loader != null) return loader.loadModel(actual);
        return legacybridge.facade.client.LegacyJsonModel.load(location);
    }
    private static final List<ICustomModelLoader> LOADERS = new java.util.concurrent.CopyOnWriteArrayList<>(List.of(new legacybridge.facade.client.LegacyVariantModel.MultiLayer(), new legacybridge.facade.client.LegacyBucketModel()));
    public static List<ICustomModelLoader> legacyBridgeLoaders() { return LOADERS; }
    /** The registered loader that accepts a model location ("ic2:models/block/wiring/cable"), or null. */
    public static ICustomModelLoader legacyBridgeLoaderFor(ResourceLocation location) {
        for (var l : LOADERS) if (l.accepts(location)) return l;
        return null;
    }
    protected ModelLoaderRegistry() {}
    /** getMissingModel: the missing-texture cube, as 1.12.2 */
    public static IModel getMissingModel() { return legacybridge.facade.client.LegacyMissingModel.INSTANCE; }
    /** getModelOrMissing: the model, or the missing-texture cube if it can't be loaded (Roost's chicken item bakes it). */
    public static IModel getModelOrMissing(ResourceLocation location) {
        try { var m = getModel(location); if (m != null) return m; } catch (Exception e) { /* missing below */ }
        return getMissingModel();
    }
    /** getModelOrLogError: as getModelOrMissing, logging why. */
    public static IModel getModelOrLogError(ResourceLocation location, String error) {
        try { var m = getModel(location); if (m != null) return m; } catch (Exception e) { org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").warn("{} ({})", error, location, e); }
        return getMissingModel();
    }
    public static legacybridge.v1122.net.minecraftforge.common.model.animation.IAnimationStateMachine loadASM(ResourceLocation p0, com.google.common.collect.ImmutableMap p1) { return legacybridge.facade.client.LegacyArmature.machine(p0, p1); }
}
