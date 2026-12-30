// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.gui;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GuiNewChat extends legacybridge.v1122.net.minecraft.client.gui.Gui {
    /** printChatMessage: into this client's chat */
    public void func_146227_a(legacybridge.v1122.net.minecraft.util.text.ITextComponent p0) {
        legacybridge.facade.backend.Backend.Holder.get().chat(null, p0.func_150254_d(), false);
    }
    protected GuiNewChat() {}
    // ---- added by tools/stubgen --merge
    public boolean func_146241_e() {
        return false; // getChatOpen: key presses never reach legacy keys while the modern chat is open
    }
    /** clearChatMessages (and the player's own sent lines, when asked) */
    public void func_146231_a(boolean sentToo) { legacybridge.facade.backend.Backend.Holder.get().clearChat(sentToo); }
    /** getSentMessages: what the up arrow goes through. shortcut: a copy, changes to it don't count */
    public java.util.List func_146238_c() { return legacybridge.facade.backend.Backend.Holder.get().sentChat(); }
    /** addToSentMessages */
    public void func_146239_a(java.lang.String line) { legacybridge.facade.backend.Backend.Holder.get().addSentChat(line); }
}
