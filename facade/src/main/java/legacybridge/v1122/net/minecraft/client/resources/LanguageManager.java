package legacybridge.v1122.net.minecraft.client.resources;

/** 1.12.2's language manager: the game's current language. */
public class LanguageManager implements IResourceManagerReloadListener {
    public static final LanguageManager LEGACY_BRIDGE = new LanguageManager();
    /** getCurrentLanguage */
    public Language func_135041_c() {
        String code = legacybridge.facade.backend.Backend.Holder.get().languageCode();
        return new Language(code, code.contains("_") ? code.substring(code.indexOf('_') + 1).toUpperCase(java.util.Locale.ROOT) : "", code, false);
    }
    protected LanguageManager() {}
}
