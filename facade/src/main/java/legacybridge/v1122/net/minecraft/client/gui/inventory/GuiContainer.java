// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.gui.inventory;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class GuiContainer extends legacybridge.v1122.net.minecraft.client.gui.GuiScreen {
    public int field_146999_f;
    public int field_147000_g;
    public legacybridge.v1122.net.minecraft.inventory.Container field_147002_h;
    public int field_147003_i;
    public int field_147009_r;
    public GuiContainer(legacybridge.v1122.net.minecraft.inventory.Container c) { field_147002_h = c; field_146999_f = 176; field_147000_g = 166; }
    /** initGui: as 1.12.2, the client player's openContainer is this window's container (Tinkers' selection packet looks for it there) */
    public void func_73866_w_() { super.func_73866_w_(); var sp = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g; if (sp != null && field_147002_h != null) sp.field_71070_bA = field_147002_h; field_147003_i = (field_146294_l - field_146999_f) / 2; field_147009_r = (field_146295_m - field_147000_g) / 2; }
    /** drawScreen: background, then foreground at the window's corner (slots are the modern screen's). */
    /** drawScreen: background, buttons, then the foreground translated to the window's corner (1.12.2). */
    public void func_73863_a(int mouseX, int mouseY, float pt) {
        legacyBridgeCornerX = field_147003_i; legacyBridgeCornerY = field_147009_r; legacyBridgeW = field_146999_f; legacyBridgeH = field_147000_g; // multi-module windows (Tinkers) widen guiLeft/xSize around their modules; the main panel's own corner is what the slots are placed from
        field_147006_u = null;
        if (field_147002_h != null) for (Object o : field_147002_h.field_75151_b) {
            var s = (legacybridge.v1122.net.minecraft.inventory.Slot) o;
            if (func_146978_c(s.field_75223_e, s.field_75221_f, 16, 16, mouseX, mouseY)) field_147006_u = s;
        }
        legacyBridgeContainerDrawn = false;
        func_146976_a(pt, mouseX, mouseY);
        super.func_73863_a(mouseX, mouseY, pt);
        legacyBridgeContainerDrawn = true;
        if (legacyBridgeInScreen) return; // the modern screen runs the foreground in its labels pass, where tooltips get the window's place
        var d = legacybridge.facade.client.LegacyRender.draw();
        if (d != null) { d.push(); d.translate(field_147003_i, field_147009_r); }
        func_146979_b(mouseX, mouseY);
        if (d != null) d.pop();
    }
    /** renderHoveredToolTip: the modern screen shows slot tooltips. */
    protected void func_191948_b(int p0, int p1) {}
    protected void func_146979_b(int p0, int p1) {}
    protected void func_146976_a(float p0, int p1, int p2) {}
    protected void func_73864_a(int p0, int p1, int p2) throws java.io.IOException { super.func_73864_a(p0, p1, p2); } // buttons; the modern menu handles slots
    protected void func_146273_a(int p0, int p1, int p2, long p3) {}
    protected void func_146286_b(int p0, int p1, int p2) { super.func_146286_b(p0, p1, p2); }
    protected void func_73869_a(char p0, int p1) { legacyBridgeKeyUnhandled = true; } // 1.12.2 closes the window here (Esc, inventory key): the modern screen does it
    /** onGuiClosed, as 1.12.2: the client's container is closed (ProjectE's chest drops its lid count here). */
    public void func_146281_b() {
        var p = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
        if (p != null && field_147002_h != null) { field_147002_h.func_75134_a(p); if (p.field_71070_bA == field_147002_h) p.field_71070_bA = p.field_71069_bz; }
    }
    public void func_73876_c() {}
    public legacybridge.v1122.net.minecraft.inventory.Slot getSlotUnderMouse() { return field_147006_u; }
    public legacybridge.v1122.net.minecraft.inventory.Slot field_147006_u; // hoveredSlot
    public int getGuiLeft() { return field_147003_i; }
    public int getGuiTop() { return field_147009_r; }
    protected GuiContainer() {}
    // ---- added by tools/stubgen --merge
    protected boolean func_193983_c(int p0, int p1, int p2, int p3) { return false; }
    /** isPointInRegion */
    protected boolean func_146978_c(int left, int top, int w, int h, int px, int py) { px -= field_147003_i; py -= field_147009_r; return px >= left - 1 && px < left + w + 1 && py >= top - 1 && py < top + h + 1; }
    protected void func_184098_a(legacybridge.v1122.net.minecraft.inventory.Slot p0, int p1, int p2, legacybridge.v1122.net.minecraft.inventory.ClickType p3) {}
    public int getXSize() { return field_146999_f; }
    public int getYSize() { return field_147000_g; }

    // ---- for the modern screen wrapping this window (D17)
    private boolean legacyBridgeInScreen;
    /** 1.12.2's drawScreen would have drawn the slots by now: what the window draws after clearing the depth buffer lies over them. */
    public boolean legacyBridgeContainerDrawn;
    public int legacyBridgeCornerX, legacyBridgeCornerY, legacyBridgeW, legacyBridgeH;
    /** The modern screen's background pass: the mod's drawScreen (background and buttons, and whatever the mod draws on top), once per frame. */
    public void legacyBridgeBackground(float pt, int mouseX, int mouseY) {
        legacyBridgeInScreen = true;
        try { func_73863_a(mouseX, mouseY, pt); } finally { legacyBridgeInScreen = false; }
    }
    /** The foreground runs with the main panel's corner and size, as it does inside 1.12.2's drawScreen (Mantle's multi-module window widens them again once drawScreen is over). */
    public void legacyBridgeForeground(int mouseX, int mouseY) {
        int l = field_147003_i, t = field_147009_r, w = field_146999_f, h = field_147000_g;
        if (legacyBridgeW > 0) { field_147003_i = legacyBridgeCornerX; field_147009_r = legacyBridgeCornerY; field_146999_f = legacyBridgeW; field_147000_g = legacyBridgeH; }
        try { func_146979_b(mouseX, mouseY); } finally { field_147003_i = l; field_147009_r = t; field_146999_f = w; field_147000_g = h; }
    }
    private boolean legacyBridgeKeyUnhandled;
    /** True if the window didn't use the key (it reached 1.12.2's own keyTyped). */
    public boolean legacyBridgeKeyTyped(char c, int key) throws java.io.IOException { legacyBridgeKeyUnhandled = false; legacyBridgeKey(c, key); return !legacyBridgeKeyUnhandled; }
    // ---- added by tools/stubgen --merge
    public void func_146977_a(legacybridge.v1122.net.minecraft.inventory.Slot p0) {
        legacybridge.facade.Stub.hit("GuiContainer.func_146977_a(Lnet/minecraft/inventory/Slot;)V");
    }
    public boolean func_146981_a(legacybridge.v1122.net.minecraft.inventory.Slot p0, int p1, int p2) {
        legacybridge.facade.Stub.hit("GuiContainer.func_146981_a(Lnet/minecraft/inventory/Slot;II)Z");
        return false;
    }
    // ---- added by tools/stubgen --merge
    public boolean field_147007_t;
    // ---- added by tools/stubgen --merge
    protected boolean func_146983_a(int p0) {
        legacybridge.facade.Stub.hit("GuiContainer.func_146983_a(I)Z");
        return false;
    }
}
