// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.gui;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Gui {
    public float field_73735_i;
    public Gui() {}
    /** drawRect */
    public static void func_73734_a(int l, int t, int r, int b, int color) { var d = legacybridge.facade.client.LegacyRender.draw(); if (d != null && !legacybridge.facade.client.LegacyRender.colorOff) d.fill(Math.min(l, r), Math.min(t, b), Math.max(l, r), Math.max(t, b), color); }
    /** drawString (with shadow) */
    /** drawCenteredString */
    public void func_73732_a(legacybridge.v1122.net.minecraft.client.gui.FontRenderer f, java.lang.String s, int x, int y, int color) { if (s != null) f.func_175063_a(s, x - f.func_78256_a(s) / 2, y, color); }
    public void func_73731_b(legacybridge.v1122.net.minecraft.client.gui.FontRenderer f, java.lang.String s, int x, int y, int color) { f.func_175063_a(s, x, y, color); }
    /** drawTexturedModalRect */
    public void func_73729_b(int x, int y, int u, int v, int w, int h) { legacybridge.facade.client.LegacyRender.blit(x, y, x + w, y + h, u / 256.0, v / 256.0, (u + w) / 256.0, (v + h) / 256.0); }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.ResourceLocation field_110324_m = new legacybridge.v1122.net.minecraft.util.ResourceLocation("textures/gui/icons.png"); // ICONS
    /** drawGradientRect. shortcut: drawn in the start colour; add a gradient to GuiDraw if a GUI looks wrong. */
    protected void func_73733_a(int l, int t, int r, int b, int start, int end) { func_73734_a(l, t, r, b, start); }
    /** drawTexturedModalRect from an atlas sprite */
    public void func_175175_a(int x, int y, legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite s, int w, int h) { legacybridge.facade.client.LegacyRender.blit(x, y, x + w, y + h, s.func_94209_e(), s.func_94206_g(), s.func_94212_f(), s.func_94210_h()); }
    // ---- added by tools/stubgen --merge
    /** drawModalRectWithCustomSizedTexture */
    public static void func_146110_a(int x, int y, float u, float v, int w, int h, float texW, float texH) {
        legacybridge.facade.client.LegacyRender.blit(x, y, x + w, y + h, u / texW, v / texH, (u + w) / texW, (v + h) / texH);
    }
    /** drawScaledCustomSizeModalRect */
    public static void func_152125_a(int x, int y, float u, float v, int uWidth, int vHeight, int w, int h, float texW, float texH) {
        legacybridge.facade.client.LegacyRender.blit(x, y, x + w, y + h, u / texW, v / texH, (u + uWidth) / texW, (v + vHeight) / texH);
    }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.ResourceLocation field_110325_k = new legacybridge.v1122.net.minecraft.util.ResourceLocation("textures/gui/options_background.png"); // OPTIONS_BACKGROUND
}
