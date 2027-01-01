package legacybridge.v1122.net.minecraft.client.gui.toasts;

import legacybridge.v1122.net.minecraft.client.Minecraft;
import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;

public class GuiToast extends legacybridge.v1122.net.minecraft.client.gui.Gui {
    public static final GuiToast LEGACY_BRIDGE = new GuiToast();
    private final java.util.Queue<IToast> legacyBridgeToasts = new java.util.concurrent.ConcurrentLinkedQueue<>();
    private long legacyBridgeSince = -1;
    /** add */
    public void func_192988_a(IToast p0) { legacyBridgeToasts.add(p0); }
    /** Each HUD frame: the first toast in the top right corner until it says HIDE, then the next. shortcut: one at a time, no slide-in, hidden behind an open window */
    public void legacyBridgeDraw(int screenWidth, long now) {
        var toast = legacyBridgeToasts.peek();
        if (toast == null) return;
        if (legacyBridgeSince < 0) legacyBridgeSince = now;
        boolean done = true; // one that throws goes too
        GlStateManager.func_179094_E();
        try {
            GlStateManager.func_179109_b(screenWidth - 160, 0, 0);
            done = toast.func_193653_a(this, now - legacyBridgeSince) != IToast.Visibility.SHOW;
        } finally {
            GlStateManager.func_179121_F();
            if (done) { legacyBridgeToasts.poll(); legacyBridgeSince = -1; }
        }
    }
    /** getMinecraft */
    public Minecraft func_192989_b() { return Minecraft.func_71410_x(); }
    protected GuiToast() {}
    public GuiToast(Minecraft p0) {
        legacybridge.facade.Stub.hit("GuiToast.<init>(Lnet/minecraft/client/Minecraft;)V");
    }
}
