package legacybridge.v1122.net.minecraftforge.client.event;

import legacybridge.v1122.net.minecraft.util.text.ITextComponent;

/** A chat line arriving at the client. shortcut: not posted yet; post it from NeoForge's event when a mod's chat paging is wanted. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class ClientChatReceivedEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private ITextComponent message;
    public ClientChatReceivedEvent(ITextComponent message) { this.message = message; }
    protected ClientChatReceivedEvent() {}
    public ITextComponent getMessage() { return message; }
    public void setMessage(ITextComponent message) { this.message = message; }
}
