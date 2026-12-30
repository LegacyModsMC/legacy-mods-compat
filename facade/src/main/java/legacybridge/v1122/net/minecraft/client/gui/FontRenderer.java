// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.gui;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FontRenderer implements legacybridge.v1122.net.minecraft.client.resources.IResourceManagerReloadListener {
    public int field_78288_b;
    public static final FontRenderer LEGACY_BRIDGE = new FontRenderer();
    { field_78288_b = 9; }
    /** drawString */
    public int func_78276_b(java.lang.String s, int x, int y, int color) { return func_175065_a(s, x, y, color, false); }
    /** Tinkers colours text with three private-use chars (U+E700 + r, g, b) before it and a section-r after; the modern font would draw them as boxes. shortcut: other formatting codes don't carry across a colour change. */
    public int func_175065_a(java.lang.String s, float x, float y, int color, boolean shadow) {
        var d = legacybridge.facade.client.LegacyRender.draw();
        if (d == null || s == null) return (int) x;
        int base = legacybridge.facade.client.LegacyRender.textColor(color), cur = base;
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
    public int func_78256_a(java.lang.String s) { var d = legacybridge.facade.client.LegacyRender.draw(); if (s == null) return 0; s = s.replaceAll("[\\uE700-\\uE7FF]{3}|\u00a7r", ""); return d == null ? s.length() * 6 : d.textWidth(s); }
    public java.lang.String func_78262_a(java.lang.String s, int w, boolean reverse) {
        if (reverse) { int i = s.length(); while (i > 0 && func_78256_a(s.substring(i - 1)) <= w) i--; return s.substring(i); }
        int i = 0; while (i < s.length() && func_78256_a(s.substring(0, i + 1)) <= w) i++; return s.substring(0, i);
    }
    /** drawSplitString */
    public void func_78279_b(java.lang.String s, int x, int y, int w, int color) { for (Object l : func_78271_c(s, w)) { func_78276_b((String) l, x, y, color); y += field_78288_b; } }
    protected FontRenderer() {}
    // ---- added by tools/stubgen --merge
    public FontRenderer(legacybridge.v1122.net.minecraft.client.settings.GameSettings p0, legacybridge.v1122.net.minecraft.util.ResourceLocation p1, legacybridge.v1122.net.minecraft.client.renderer.texture.TextureManager p2, boolean p3) {
        legacybridge.facade.Stub.hit("FontRenderer.<init>(Lnet/minecraft/client/settings/GameSettings;Lnet/minecraft/util/ResourceLocation;Lnet/minecraft/client/renderer/texture/TextureManager;Z)V");
    }
    /** drawStringWithShadow */
    public int func_175063_a(java.lang.String s, float x, float y, int color) { return func_175065_a(s, x, y, color, true); }
    /** getCharWidth */
    public int func_78263_a(char c) { return func_78256_a(String.valueOf(c)); }
    /** trimStringToWidth */
    public java.lang.String func_78269_a(java.lang.String s, int w) { return func_78262_a(s, w, false); }
    /** getWordWrappedHeight */
    public int func_78267_b(java.lang.String s, int w) { return field_78288_b * func_78271_c(s, w).size(); }
    public void func_78264_a(boolean p0) {
        legacybridge.facade.Stub.hit("FontRenderer.func_78264_a(Z)V");
    }
    public boolean func_82883_a() {
        legacybridge.facade.Stub.hit("FontRenderer.func_82883_a()Z");
        return false;
    }
    public void func_78275_b(boolean p0) {
        legacybridge.facade.Stub.hit("FontRenderer.func_78275_b(Z)V");
    }
    /** listFormattedStringToWidth: word wrap. shortcut: formatting codes aren't carried to the next line. */
    public java.util.List func_78271_c(java.lang.String s, int w) {
        java.util.List<String> out = new java.util.ArrayList<>();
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
    public boolean func_78260_a() {
        legacybridge.facade.Stub.hit("FontRenderer.func_78260_a()Z");
        return false;
    }
    public int func_175064_b(char p0) {
        legacybridge.facade.Stub.hit("FontRenderer.func_175064_b(C)I");
        return 0;
    }
    // ---- added by tools/stubgen --merge
    public float func_78277_a(char p0, boolean p1) {
        legacybridge.facade.Stub.hit("FontRenderer.func_78277_a(CZ)F");
        return 0F;
    }
    /** renderString */
    public int func_180455_b(java.lang.String s, float x, float y, int color, boolean shadow) { return func_175065_a(s, x, y, color, shadow); }
    /** wrapFormattedStringToWidth */
    public java.lang.String func_78280_d(java.lang.String s, int w) { return java.lang.String.join("\n", (java.util.List<String>) func_78271_c(s, w)); }
    /** sizeStringToWidth: how many characters fit, breaking at the last space (Tinkers' CustomFontRenderer recurses on it, so 0 never ends). shortcut: formatting codes count as text. */
    public int func_78259_e(java.lang.String s, int w) {
        int space = -1, i = 0;
        for (; i < s.length(); i++) {
            if (s.charAt(i) == ' ') space = i;
            if (s.charAt(i) == '\n') return i;
            if (func_78256_a(s.substring(0, i + 1)) > w) { i = space >= 0 ? space : Math.max(i, 1); return i; }
        }
        return i;
    }
    protected void setColor(float p0, float p1, float p2, float p3) {
        legacybridge.facade.Stub.hit("FontRenderer.setColor(FFFF)V");
    }
    // ---- added by tools/stubgen --merge
    /** getFormatFromString: the formatting codes in force at the end of the text (a wrapped line starts with them) */
    public static java.lang.String func_78282_e(java.lang.String p0) {
        String s = "";
        for (int i = p0.indexOf('\u00a7'); i >= 0 && i < p0.length() - 1; i = p0.indexOf('\u00a7', i + 1)) {
            char c = Character.toLowerCase(p0.charAt(i + 1));
            if ("0123456789abcdef".indexOf(c) >= 0) s = "\u00a7" + c;
            else if ("klmnor".indexOf(c) >= 0) s += "\u00a7" + c;
        }
        return s;
    }
    // ---- added by tools/stubgen --merge
    public float func_78266_a(int p0, boolean p1) {
        legacybridge.facade.Stub.hit("FontRenderer.func_78266_a(IZ)F");
        return 0F;
    }
}
