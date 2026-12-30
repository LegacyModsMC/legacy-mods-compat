package legacybridge.v1122.net.minecraftforge.fml.common;

/** shortcut: an API is present when a mod of that name is loaded; @API package names are not collected. Add them when a mod's optional part stays off for it. */
public class ModAPIManager {
    public static final ModAPIManager INSTANCE = new ModAPIManager();
    public boolean hasAPI(String api) { return Loader.isModLoaded(api); }
}
