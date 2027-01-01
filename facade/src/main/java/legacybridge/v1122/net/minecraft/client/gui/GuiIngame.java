package legacybridge.v1122.net.minecraft.client.gui;

public class GuiIngame extends Gui {
    public GuiNewChat func_146158_b() {
        return chat; // getChatGUI
    }
    public static final GuiIngame LEGACY_BRIDGE = new GuiIngame();
    private final GuiNewChat chat = new GuiNewChat() {};
    protected GuiIngame() {}
    public int field_92017_k;
    /** setRecordPlayingMessage */
    public void func_73833_a(String p0) { legacybridge.facade.backend.Backend.Holder.get().nowPlaying(p0); }
}
