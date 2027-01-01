package legacybridge.v1122.net.minecraft.client.gui;

import legacybridge.facade.backend.Backend;

public class GuiNewChat extends Gui {
    /** printChatMessage: into this client's chat */
    public void func_146227_a(legacybridge.v1122.net.minecraft.util.text.ITextComponent p0) {
        Backend.Holder.get().chat(null, p0.func_150254_d(), false);
    }
    protected GuiNewChat() {}
    public boolean func_146241_e() {
        return false; // getChatOpen: key presses never reach legacy keys while the modern chat is open
    }
    /** clearChatMessages (and the player's own sent lines, when asked) */
    public void func_146231_a(boolean sentToo) { Backend.Holder.get().clearChat(sentToo); }
    /** getSentMessages: what the up arrow goes through. shortcut: a copy, changes to it don't count */
    public java.util.List func_146238_c() { return Backend.Holder.get().sentChat(); }
    /** addToSentMessages */
    public void func_146239_a(String line) { Backend.Holder.get().addSentChat(line); }
}
