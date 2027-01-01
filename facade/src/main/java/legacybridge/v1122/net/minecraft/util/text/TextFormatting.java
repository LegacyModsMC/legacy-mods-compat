package legacybridge.v1122.net.minecraft.util.text;

import java.util.Locale;

public enum TextFormatting {
    BLACK, DARK_BLUE, DARK_GREEN, DARK_AQUA, DARK_RED, DARK_PURPLE, GOLD, GRAY, DARK_GRAY, BLUE, GREEN, AQUA, RED, LIGHT_PURPLE, YELLOW, WHITE, OBFUSCATED, BOLD, STRIKETHROUGH, UNDERLINE, ITALIC, RESET;
    private static final String CODES = "0123456789abcdefklmnor";
    /** isColor */
    public boolean func_96302_c() { return ordinal() < 16; }
    /** getFriendlyName */
    public String func_96297_d() { return name().toLowerCase(Locale.ROOT); }
    /** The formatting code mods put into their texts: the section sign and one character. */
    @Override public String toString() { return "\u00a7" + CODES.charAt(ordinal()); }
    /** getTextWithoutFormattingCodes */
    public static String func_110646_a(String text) { return text == null ? null : text.replaceAll("(?i)\u00a7[0-9A-FK-OR]", ""); }
    /** getValueByName: by friendly name, any case; null when unknown */
    public static TextFormatting func_96300_b(String name) {
        if (name == null) return null;
        String wanted = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
        for (var f : values()) if (f.name().toLowerCase(Locale.ROOT).replace("_", "").equals(wanted)) return f;
        return null;
    }
    /** fromColorIndex: 0..15 a colour, below 0 RESET, else null */
    public static TextFormatting func_175744_a(int index) {
        return index < 0 ? RESET : index < 16 ? values()[index] : null;
    }
    /** getColorIndex: 0..15 for a colour, -1 for a format code */
    public int func_175746_b() { return func_96302_c() ? ordinal() : -1; }
    /** isFancyStyling: a style, not a colour or RESET */
    public boolean func_96301_b() { return ordinal() >= 16 && this != RESET; }
}
