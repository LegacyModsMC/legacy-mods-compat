package legacybridge.v1122.mezz.jei.util;

/** JEI 4.x's translation helper. */
public final class Translator {
    private Translator() {}
    public static String translateToLocal(String key) { return legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_74838_a(key); }
    public static String translateToLocalFormatted(String key, Object... args) { return legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_74837_a(key, args); }
}
