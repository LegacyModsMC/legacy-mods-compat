package legacybridge.v1122.net.minecraftforge.event;

import legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP;
import legacybridge.v1122.net.minecraft.util.text.ITextComponent;

/** A player's chat message before the others see it; cancelled: they don't. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class ServerChatEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private EntityPlayerMP player;
    private String message, username;
    private ITextComponent component;
    public ServerChatEvent(EntityPlayerMP player, String message, ITextComponent component) {
        this.player = player; this.message = message; this.component = component; this.username = player.func_70005_c_();
    }
    protected ServerChatEvent() {}
    public EntityPlayerMP getPlayer() { return player; }
    public String getMessage() { return message; }
    public String getUsername() { return username; }
    public ITextComponent getComponent() { return component; }
    public void setComponent(ITextComponent component) { this.component = component; }
}
