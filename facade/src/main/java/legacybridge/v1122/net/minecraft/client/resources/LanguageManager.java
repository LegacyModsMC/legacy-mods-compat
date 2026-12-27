package legacybridge.v1122.net.minecraft.client.resources;

/** 1.12.2's language manager: the game's current language. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LanguageManager implements legacybridge.v1122.net.minecraft.client.resources.IResourceManagerReloadListener {
    public static final LanguageManager LEGACY_BRIDGE = new LanguageManager();
    /** getCurrentLanguage */
    public Language func_135041_c() {
        String code = legacybridge.facade.backend.Backend.Holder.get().languageCode();
        return new Language(code, code.contains("_") ? code.substring(code.indexOf('_') + 1).toUpperCase(java.util.Locale.ROOT) : "", code, false);
    }
    protected LanguageManager() {}
    // ---- added by tools/stubgen --merge
    public boolean func_135042_a() {
        legacybridge.facade.Stub.hit("LanguageManager.func_135042_a()Z");
        return false;
    }
    public boolean func_135044_b() {
        legacybridge.facade.Stub.hit("LanguageManager.func_135044_b()Z");
        return false;
    }
}
