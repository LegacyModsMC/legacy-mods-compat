// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.gui.toasts;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GuiToast extends legacybridge.v1122.net.minecraft.client.gui.Gui {
    public static final GuiToast LEGACY_BRIDGE = new GuiToast();
    private final java.util.Queue<legacybridge.v1122.net.minecraft.client.gui.toasts.IToast> legacyBridgeToasts = new java.util.concurrent.ConcurrentLinkedQueue<>();
    private long legacyBridgeSince = -1;
    /** add */
    public void func_192988_a(legacybridge.v1122.net.minecraft.client.gui.toasts.IToast p0) { legacyBridgeToasts.add(p0); }
    /** Each HUD frame: the first toast in the top right corner until it says HIDE, then the next. shortcut: one at a time, no slide-in, hidden behind an open window */
    public void legacyBridgeDraw(int screenWidth, long now) {
        var toast = legacyBridgeToasts.peek();
        if (toast == null) return;
        if (legacyBridgeSince < 0) legacyBridgeSince = now;
        boolean done = true; // one that throws goes too
        legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179094_E();
        try {
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179109_b(screenWidth - 160, 0, 0);
            done = toast.func_193653_a(this, now - legacyBridgeSince) != legacybridge.v1122.net.minecraft.client.gui.toasts.IToast.Visibility.SHOW;
        } finally {
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179121_F();
            if (done) { legacyBridgeToasts.poll(); legacyBridgeSince = -1; }
        }
    }
    /** getMinecraft */
    public legacybridge.v1122.net.minecraft.client.Minecraft func_192989_b() { return legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x(); }
    protected GuiToast() {}
    // ---- added by tools/stubgen --merge
    public GuiToast(legacybridge.v1122.net.minecraft.client.Minecraft p0) {
        legacybridge.facade.Stub.hit("GuiToast.<init>(Lnet/minecraft/client/Minecraft;)V");
    }
    public void func_191783_a(legacybridge.v1122.net.minecraft.client.gui.ScaledResolution p0) {
        legacybridge.facade.Stub.hit("GuiToast.func_191783_a(Lnet/minecraft/client/gui/ScaledResolution;)V");
    }
    public legacybridge.v1122.net.minecraft.client.gui.toasts.IToast func_192990_a(java.lang.Class p0, java.lang.Object p1) {
        legacybridge.facade.Stub.hit("GuiToast.func_192990_a(Ljava/lang/Class;Ljava/lang/Object;)Lnet/minecraft/client/gui/toasts/IToast;");
        return null;
    }
    public void func_191788_b() {
        legacybridge.facade.Stub.hit("GuiToast.func_191788_b()V");
    }
}
