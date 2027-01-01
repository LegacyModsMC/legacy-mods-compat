package legacybridge.v1122.net.minecraft.client.gui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import legacybridge.facade.client.LegacyRender;
import legacybridge.v1122.org.lwjgl.input.Keyboard;

public abstract class GuiScreen extends Gui implements GuiYesNoCallback {
    public legacybridge.v1122.net.minecraft.client.Minecraft field_146297_k;
    public legacybridge.v1122.net.minecraft.client.renderer.RenderItem field_146296_j;
    public int field_146294_l;
    public int field_146295_m;
    public List field_146292_n = new ArrayList(); // 1.12 initialises buttonList in the field declaration (Tinkers adds buttons in its GUI constructor)
    public boolean field_146291_p;
    public FontRenderer field_146289_q;
    public boolean keyHandled;
    public boolean mouseHandled;
    public static String func_146277_j() { return ""; }
    public static void func_146275_d(String p0) {}
    /** renderToolTip: the modern screen shows item tooltips. */
    protected void func_146285_a(legacybridge.v1122.net.minecraft.item.ItemStack p0, int p1, int p2) {}
    /** drawHoveringText */
    public void func_146283_a(List lines, int x, int y) { var d = LegacyRender.draw(); if (d != null && lines != null && !lines.isEmpty()) d.tooltip(lines, x, y); }
    /** actionPerformed */
    protected void func_146284_a(GuiButton p0) throws IOException {}
    /** handleMouseInput: the modern screen sends clicks in. */
    public void func_146274_d() {}
    /** onGuiClosed */
    public void func_146281_b() {}
    /** drawDefaultBackground: the modern screen dims the world. */
    public void func_146276_q_() {}
    /** isCtrlKeyDown */
    public static boolean func_146271_m() { var d = LegacyRender.draw(); return d != null && d.ctrlDown(); }
    /** isShiftKeyDown */
    public static boolean func_146272_n() { var d = LegacyRender.draw(); return d != null ? d.shiftDown() : Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54); }
    /** isAltKeyDown */
    public static boolean func_175283_s() { return false; }
    public GuiScreen() {}
    // the bridge's screens send input in (the methods themselves are protected, as 1.12.2's)
    public void legacyBridgeMouseClicked(int x, int y, int button) throws IOException { func_73864_a(x, y, button); }
    public void legacyBridgeMouseReleased(int x, int y, int button) { func_146286_b(x, y, button); }
    public void legacyBridgeMouseDragged(int x, int y, int button, long sinceClick) { func_146273_a(x, y, button, sinceClick); }
    public void legacyBridgeMouseInput() throws IOException { func_146274_d(); }
    /** The character of the key event the window is being told about (Keyboard.getEventCharacter). */
    public static char legacyBridgeTyped;
    /** A pressed key, as 1.12.2 told a window: through handleKeyboardInput, which passes it to keyTyped. shortcut: releases aren't sent; add when a window acts on one */
    public void legacyBridgeKey(char c, int key) throws IOException {
        legacyBridgeTyped = c;
        Keyboard.legacyBridgeEvent(key, true);
        func_146282_l();
    }
    protected GuiButton field_146290_a; // selectedButton
    /** drawScreen: the buttons (labels are drawn by the mods' own code) */
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        if (field_146292_n != null) for (Object b : new ArrayList(field_146292_n)) ((GuiButton) b).func_191745_a(field_146297_k, mouseX, mouseY, partialTicks);
    }
    /** keyTyped: the modern screen handles Escape and the inventory key. */
    protected void func_73869_a(char p0, int p1) {}
    /** mouseClicked: a left click presses the button under the mouse (actionPerformed) */
    protected void func_73864_a(int mouseX, int mouseY, int button) throws IOException {
        if (button != 0 || field_146292_n == null) return;
        for (Object o : new ArrayList(field_146292_n)) {
            var b = (GuiButton) o;
            if (b.func_146116_c(field_146297_k, mouseX, mouseY)) {
                var pre = new legacybridge.v1122.net.minecraftforge.client.event.GuiScreenEvent.ActionPerformedEvent.Pre(this, b, field_146292_n);
                if (legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(pre)) return; // as 1.12.2's GuiScreen.mouseClicked
                field_146290_a = b;
                b.func_146113_a(field_146297_k == null ? null : field_146297_k.func_147118_V());
                func_146284_a(b);
                return;
            }
        }
    }
    /** mouseReleased: the pressed button hears it */
    protected void func_146286_b(int mouseX, int mouseY, int state) {
        if (field_146290_a != null && state == 0) { field_146290_a.func_146118_a(mouseX, mouseY); field_146290_a = null; }
    }
    protected void func_146273_a(int p0, int p1, int p2, long p3) {}
    /** updateScreen */
    public void func_73876_c() {}
    public void func_146278_c(int p0) {}
    /** doesGuiPauseGame */
    public boolean func_73868_f() { return false; }

    /** setWorldAndResolution */
    public void func_146280_a(legacybridge.v1122.net.minecraft.client.Minecraft mc, int width, int height) {
        field_146297_k = mc;
        field_146296_j = mc.func_175599_af();
        field_146289_q = mc.field_71466_p;
        field_146294_l = width;
        field_146295_m = height;
        if (field_146292_n == null) field_146292_n = new ArrayList();
        field_146292_n.clear();
        func_73866_w_();
    }
    /** initGui */
    public void func_73866_w_() {}
    /** addButton (1.12): adds to buttonList and returns it */
    protected GuiButton func_189646_b(GuiButton b) {
        if (field_146292_n == null) field_146292_n = new ArrayList();
        field_146292_n.add(b);
        return b;
    }
    public List field_146293_o;
    public void func_146269_k() {
        // handleInput: likewise
    }
    /** handleKeyboardInput: a pressed key, or a character without one, is typed */
    public void func_146282_l() throws IOException {
        int key = Keyboard.getEventKey();
        if (Keyboard.getEventKeyState() || key == 0 && legacyBridgeTyped >= ' ') func_73869_a(legacyBridgeTyped, key);
    }
    public java.net.URI field_175286_t; // clickedLinkURI
}
