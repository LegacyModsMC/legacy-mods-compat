// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.gui;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GuiIngame extends legacybridge.v1122.net.minecraft.client.gui.Gui {
    public legacybridge.v1122.net.minecraft.client.gui.GuiNewChat func_146158_b() {
        return chat; // getChatGUI
    }
    public static final GuiIngame LEGACY_BRIDGE = new GuiIngame();
    private final GuiNewChat chat = new GuiNewChat() {};
    protected GuiIngame() {}
    // ---- added by tools/stubgen --merge
    public int func_73834_c() {
        legacybridge.facade.Stub.hit("GuiIngame.func_73834_c()I");
        return 0;
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.client.gui.FontRenderer func_175179_f() {
        legacybridge.facade.Stub.hit("GuiIngame.func_175179_f()Lnet/minecraft/client/gui/FontRenderer;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    public int field_92017_k;
    public legacybridge.v1122.net.minecraft.client.gui.GuiBossOverlay func_184046_j() {
        legacybridge.facade.Stub.hit("GuiIngame.func_184046_j()Lnet/minecraft/client/gui/GuiBossOverlay;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    /** setRecordPlayingMessage */
    public void func_73833_a(java.lang.String p0) { legacybridge.facade.backend.Backend.Holder.get().nowPlaying(p0); }
}
