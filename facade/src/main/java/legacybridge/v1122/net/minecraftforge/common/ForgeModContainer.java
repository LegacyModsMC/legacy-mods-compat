// Started as a GENERATED STUB (tools/stubgen); getConfig hand-implemented to Forge 1.12.2 (config/forge.cfg).
package legacybridge.v1122.net.minecraftforge.common;

import legacybridge.v1122.net.minecraftforge.common.config.Configuration;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ForgeModContainer extends legacybridge.v1122.net.minecraftforge.fml.common.DummyModContainer implements legacybridge.v1122.net.minecraftforge.fml.common.WorldAccessContainer {
    public static boolean replaceVanillaBucketModel = true;
    private static Configuration config;

    /** Forge's own config, which some mods read or adjust (Tinkers sets client/replaceVanillaBucketModel). */
    public static synchronized Configuration getConfig() {
        if (config == null) {
            config = new Configuration(new java.io.File(legacybridge.v1122.net.minecraftforge.fml.common.Loader.instance().getConfigDir(), "forge.cfg"));
            // shortcut: only the properties a target mod reads; add Forge's others as mods need them.
            replaceVanillaBucketModel = config.get(Configuration.CATEGORY_CLIENT, "replaceVanillaBucketModel", true).getBoolean();
        }
        return config;
    }
    private static ForgeModContainer instance;
    protected ForgeModContainer() {}
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraftforge.fluids.UniversalBucket universalBucket;
    public static legacybridge.v1122.net.minecraftforge.common.ForgeModContainer getInstance() {
        if (instance == null) instance = new ForgeModContainer();
        instance.universalBucket = legacybridge.v1122.net.minecraftforge.fluids.UniversalBucket.instance(); // null until a mod enables it, as Forge
        return instance;
    }
    // ---- added by tools/stubgen --merge
    public static boolean allowEmissiveItems;
    // ---- added by tools/stubgen --merge
    public static boolean disableVersionCheck;
}
