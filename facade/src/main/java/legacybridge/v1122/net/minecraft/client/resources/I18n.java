package legacybridge.v1122.net.minecraft.client.resources;

/** 1.12.2's client translation lookup (D20), over Locale. shortcut: always en_us; follow the modern language setting when someone plays in another. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class I18n {
    private static Locale field_135054_a = load(); // i18nLocale, found by type (IC2)

    private static Locale load() {
        Locale l = new Locale();
        l.func_135022_a(legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_110442_L(), java.util.List.of("en_us"));
        return l;
    }

    static void func_135051_a(Locale l) { field_135054_a = l; }

    /** The game's resources reloaded: the language files again (1.12.2's LanguageManager, before the other listeners). */
    public static void legacyBridgeReload() {
        field_135054_a.func_135022_a(legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_110442_L(), java.util.List.of("en_us"));
    }

    /** format */
    public static java.lang.String func_135052_a(java.lang.String key, java.lang.Object[] args) { return field_135054_a.func_135023_a(key, args); }

    /** hasKey */
    public static boolean func_188566_a(java.lang.String key) { return field_135054_a.func_188568_a(key); }

    protected I18n() {}
}
