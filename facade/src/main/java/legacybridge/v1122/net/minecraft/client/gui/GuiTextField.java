// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.gui;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GuiTextField extends legacybridge.v1122.net.minecraft.client.gui.Gui {
    public int field_146209_f;
    public int field_146210_g;
    public int field_146218_h;
    private legacybridge.v1122.net.minecraft.client.gui.FontRenderer font;
    private String text = "";
    private int maxLength = 32, textColor = 14737632, disabledColor = 7368816;
    private boolean focused, visible = true, enabled = true, background = true;
    /** The 1.12.2 text box, minimal: text, length limit, focus, typing at the end, a plain box. shortcut: no cursor movement, selection or clipboard; add them when a mod needs more than typing and clearing. */
    public GuiTextField(int id, legacybridge.v1122.net.minecraft.client.gui.FontRenderer font, int x, int y, int w, int h) {
        this.font = font; field_146209_f = x; field_146210_g = y; field_146218_h = w; field_146219_i = h;
    }
    /** updateCursorCounter: the cursor blinks by the clock */
    public void func_146178_a() {}
    public void func_146180_a(java.lang.String t) { set(t == null ? "" : t); }
    private com.google.common.base.Predicate validator;
    private boolean canLoseFocus = true;
    /** The text as cut to length, unless the mod's own rule refuses it. */
    private void set(String t) {
        if (t.length() > maxLength) t = t.substring(0, maxLength);
        if (validator == null || validator.apply(t)) text = t;
    }
    public java.lang.String func_146179_b() { return text; }
    /** setValidator */
    public void func_175205_a(com.google.common.base.Predicate p0) { validator = p0; }
    public boolean func_146201_a(char c, int key) {
        if (!focused || !enabled) return false;
        if (key == 14) { if (!text.isEmpty()) set(text.substring(0, text.length() - 1)); return true; } // Backspace
        if (legacybridge.v1122.net.minecraft.util.ChatAllowedCharacters.func_71566_a(c) && text.length() < maxLength) { set(text + c); return true; }
        return false;
    }
    public boolean func_146192_a(int mx, int my, int button) {
        boolean in = mx >= field_146209_f && mx < field_146209_f + field_146218_h && my >= field_146210_g && my < field_146210_g + field_146219_i;
        if (in || canLoseFocus) focused = in && enabled;
        if (in && button == 1) text = ""; // 1.12.2 only cleared on right-click in a few mods' own code; harmless here
        return in;
    }
    public void func_146194_f() {
        if (!visible) return;
        if (background) { func_73734_a(field_146209_f - 1, field_146210_g - 1, field_146209_f + field_146218_h + 1, field_146210_g + field_146219_i + 1, 0xFFA0A0A0); func_73734_a(field_146209_f, field_146210_g, field_146209_f + field_146218_h, field_146210_g + field_146219_i, 0xFF000000); }
        int x = background ? field_146209_f + 4 : field_146209_f, y = background ? field_146210_g + (field_146219_i - 8) / 2 : field_146210_g;
        font.func_175063_a(text + (focused && (System.currentTimeMillis() / 500) % 2 == 0 ? "_" : ""), x, y, enabled ? textColor : disabledColor);
    }
    public void func_146203_f(int n) { maxLength = n; if (text.length() > n) text = text.substring(0, n); }
    public void func_146189_e(boolean v) { visible = v; }
    protected GuiTextField() {}
    // ---- added by tools/stubgen --merge
    public int field_146219_i;
    /** setCursorPosition, getCursorPosition: always at the end */
    public void func_146190_e(int p0) {}
    public int func_146198_h() { return text.length(); }
    public void func_146185_a(boolean v) { background = v; }
    public void func_146193_g(int c) { textColor = c; }
    public void func_146195_b(boolean v) { focused = v; }
    public boolean func_146206_l() { return focused; }
    /** getSelectionEnd: nothing is ever selected */
    public int func_146186_n() { return text.length(); }
    public void func_146199_i(int p0) {}
    // ---- added by tools/stubgen --merge
    public void func_146204_h(int c) { disabledColor = c; }
    // ---- added by tools/stubgen --merge
    public boolean func_146176_q() { return visible; }
    // ---- added by tools/stubgen --merge
    /** setCanLoseFocus */
    public void func_146205_d(boolean p0) { canLoseFocus = p0; if (!p0) focused = true; }
    // ---- added by tools/stubgen --merge
    /** setCursorPositionZero */
    public void func_146196_d() {}
    /** getSelectedText. shortcut: no selecting in this field */
    public java.lang.String func_146207_c() { return ""; }
}
