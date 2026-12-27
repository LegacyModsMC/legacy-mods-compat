// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.gui;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GuiButton extends legacybridge.v1122.net.minecraft.client.gui.Gui {
    // 1.12.2's button, drawn with the game's own button sprites (D20 input)
    public int field_146120_f;            // width
    public int field_146121_g;            // height
    public int field_146128_h;            // x
    public int field_146129_i;            // y
    public java.lang.String field_146126_j; // displayString
    public int field_146127_k;            // id
    public boolean field_146124_l = true; // enabled
    public boolean field_146125_m = true; // visible
    protected boolean field_146123_n;     // hovered
    public int packedFGColour;            // Forge: text colour, 0 for the default

    public GuiButton(int id, int x, int y, java.lang.String text) { this(id, x, y, 200, 20, text); }
    public GuiButton(int id, int x, int y, int w, int h, java.lang.String text) {
        field_146127_k = id; field_146128_h = x; field_146129_i = y; field_146120_f = w; field_146121_g = h; field_146126_j = text;
    }
    protected GuiButton() { this(0, 0, 0, 200, 20, ""); }

    /** getHoverState: 0 disabled, 1 normal, 2 hovered */
    protected int func_146114_a(boolean hovered) { return !field_146124_l ? 0 : hovered ? 2 : 1; }
    /** drawButton */
    public void func_191745_a(legacybridge.v1122.net.minecraft.client.Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!field_146125_m) return;
        field_146123_n = mouseX >= field_146128_h && mouseY >= field_146129_i && mouseX < field_146128_h + field_146120_f && mouseY < field_146129_i + field_146121_g;
        var d = legacybridge.facade.client.LegacyRender.draw();
        if (d != null) d.button(field_146128_h, field_146129_i, field_146120_f, field_146121_g, func_146114_a(field_146123_n));
        func_146119_b(mc, mouseX, mouseY);
        int color = packedFGColour != 0 ? packedFGColour : !field_146124_l ? 0xA0A0A0 : field_146123_n ? 0xFFFFA0 : 0xE0E0E0;
        if (mc != null && mc.field_71466_p != null) func_73732_a(mc.field_71466_p, field_146126_j, field_146128_h + field_146120_f / 2, field_146129_i + (field_146121_g - 8) / 2, color);
    }
    /** mouseDragged: nothing for a plain button */
    protected void func_146119_b(legacybridge.v1122.net.minecraft.client.Minecraft mc, int mouseX, int mouseY) {}
    /** mouseReleased */
    public void func_146118_a(int mouseX, int mouseY) {}
    /** mousePressed: enabled, visible and under the mouse */
    public boolean func_146116_c(legacybridge.v1122.net.minecraft.client.Minecraft mc, int mouseX, int mouseY) {
        return field_146124_l && field_146125_m && mouseX >= field_146128_h && mouseY >= field_146129_i && mouseX < field_146128_h + field_146120_f && mouseY < field_146129_i + field_146121_g;
    }
    /** isMouseOver */
    public boolean func_146115_a() { return field_146123_n; }
    /** playPressSound */
    public void func_146113_a(legacybridge.v1122.net.minecraft.client.audio.SoundHandler sounds) { legacybridge.facade.backend.Backend.Holder.get().uiClick(); }
    /** getButtonWidth */
    public int func_146117_b() { return field_146120_f; }
    /** setWidth */
    public void func_175211_a(int w) { field_146120_f = w; }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.ResourceLocation field_146122_a = new legacybridge.v1122.net.minecraft.util.ResourceLocation("textures/gui/widgets.png"); // BUTTON_TEXTURES
    public void func_146111_b(int p0, int p1) {
        legacybridge.facade.Stub.hit("GuiButton.func_146111_b(II)V");
    }
}
