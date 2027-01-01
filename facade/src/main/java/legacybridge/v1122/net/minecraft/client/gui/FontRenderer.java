package legacybridge.v1122.net.minecraft.client.gui;

import java.util.List;
import legacybridge.facade.client.LegacyRender;

public class FontRenderer implements legacybridge.v1122.net.minecraft.client.resources.IResourceManagerReloadListener {
    public int field_78288_b;
    public static final FontRenderer LEGACY_BRIDGE = new FontRenderer();
    { field_78288_b = 9; }
    /** drawString */
    public int func_78276_b(String s, int x, int y, int color) { return func_175065_a(s, x, y, color, false); }
    /** Tinkers colours text with three private-use chars (U+E700 + r, g, b) before it and a section-r after; the modern font would draw them as boxes. shortcut: other formatting codes don't carry across a colour change. */
    public int func_175065_a(String s, float x, float y, int color, boolean shadow) {
        var d = LegacyRender.draw();
        if (d == null || s == null) return (int) x;
        int base = LegacyRender.textColor(color), cur = base;
        StringBuilder seg = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean marker = c >= 0xE700 && c <= 0xE7FF && i + 2 < s.length() && s.charAt(i + 1) >= 0xE700 && s.charAt(i + 2) >= 0xE700;
            if (!marker && !(c == '\u00a7' && i + 1 < s.length() && s.charAt(i + 1) == 'r')) { seg.append(c); continue; }
            if (seg.length() > 0) { x = d.text(seg.toString(), x, y, cur, shadow); seg.setLength(0); }
            if (marker) { cur = 0xFF000000 | (c & 0xFF) << 16 | (s.charAt(i + 1) & 0xFF) << 8 | (s.charAt(i + 2) & 0xFF); i += 2; }
            else { cur = base; i++; }
        }
        return seg.length() == 0 ? (int) x : d.text(seg.toString(), x, y, cur, shadow);
    }
    /** getStringWidth */
    public int func_78256_a(String s) { var d = LegacyRender.draw(); if (s == null) return 0; s = s.replaceAll("[\\uE700-\\uE7FF]{3}|\u00a7r", ""); return d == null ? s.length() * 6 : d.textWidth(s); }
    public String func_78262_a(String s, int w, boolean reverse) {
        if (reverse) { int i = s.length(); while (i > 0 && func_78256_a(s.substring(i - 1)) <= w) i--; return s.substring(i); }
        int i = 0; while (i < s.length() && func_78256_a(s.substring(0, i + 1)) <= w) i++; return s.substring(0, i);
    }
    /** drawSplitString */
    public void func_78279_b(String s, int x, int y, int w, int color) { for (Object l : func_78271_c(s, w)) { func_78276_b((String) l, x, y, color); y += field_78288_b; } }
    protected FontRenderer() {}
    public FontRenderer(legacybridge.v1122.net.minecraft.client.settings.GameSettings p0, legacybridge.v1122.net.minecraft.util.ResourceLocation p1, legacybridge.v1122.net.minecraft.client.renderer.texture.TextureManager p2, boolean p3) {
        legacybridge.facade.Stub.hit("FontRenderer.<init>(Lnet/minecraft/client/settings/GameSettings;Lnet/minecraft/util/ResourceLocation;Lnet/minecraft/client/renderer/texture/TextureManager;Z)V");
    }
    /** drawStringWithShadow */
    public int func_175063_a(String s, float x, float y, int color) { return func_175065_a(s, x, y, color, true); }
    /** getCharWidth */
    public int func_78263_a(char c) { return func_78256_a(String.valueOf(c)); }
    /** trimStringToWidth */
    public String func_78269_a(String s, int w) { return func_78262_a(s, w, false); }
    /** getWordWrappedHeight */
    public int func_78267_b(String s, int w) { return field_78288_b * func_78271_c(s, w).size(); }
    /** listFormattedStringToWidth: word wrap. shortcut: formatting codes aren't carried to the next line. */
    public List func_78271_c(String s, int w) {
        List<String> out = new java.util.ArrayList<>();
        for (String para : s.split("\n", -1)) {
            StringBuilder line = new StringBuilder();
            for (String word : para.split(" ")) {
                String next = line.length() == 0 ? word : line + " " + word;
                if (line.length() > 0 && func_78256_a(next) > w) { out.add(line.toString()); line = new StringBuilder(word); }
                else line = new StringBuilder(next);
            }
            out.add(line.toString());
        }
        return out;
    }
    /** renderString */
    public int func_180455_b(String s, float x, float y, int color, boolean shadow) { return func_175065_a(s, x, y, color, shadow); }
    /** wrapFormattedStringToWidth */
    public String func_78280_d(String s, int w) { return String.join("\n", (List<String>) func_78271_c(s, w)); }
    /** sizeStringToWidth: how many characters fit, breaking at the last space (Tinkers' CustomFontRenderer recurses on it, so 0 never ends). shortcut: formatting codes count as text. */
    public int func_78259_e(String s, int w) {
        int space = -1, i = 0;
        for (; i < s.length(); i++) {
            if (s.charAt(i) == ' ') space = i;
            if (s.charAt(i) == '\n') return i;
            if (func_78256_a(s.substring(0, i + 1)) > w) { i = space >= 0 ? space : Math.max(i, 1); return i; }
        }
        return i;
    }
    /** getFormatFromString: the formatting codes in force at the end of the text (a wrapped line starts with them) */
    public static String func_78282_e(String p0) {
        String s = "";
        for (int i = p0.indexOf('\u00a7'); i >= 0 && i < p0.length() - 1; i = p0.indexOf('\u00a7', i + 1)) {
            char c = Character.toLowerCase(p0.charAt(i + 1));
            if ("0123456789abcdef".indexOf(c) >= 0) s = "\u00a7" + c;
            else if ("klmnor".indexOf(c) >= 0) s += "\u00a7" + c;
        }
        return s;
    }
}
