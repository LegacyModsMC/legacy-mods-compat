// Started as a GENERATED STUB (tools/stubgen); Forge 1.12.2's window open/close events, posted when the bridge opens a legacy window.
package legacybridge.v1122.net.minecraftforge.event.entity.player;

import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.inventory.Container;

public class PlayerContainerEvent extends PlayerEvent {
    private final Container container;
    public Container getContainer() { return container; }
    protected PlayerContainerEvent() { container = null; }
    public PlayerContainerEvent(EntityPlayer player, Container container) { super(player); this.container = container; }

    public static class Open extends PlayerContainerEvent {
        protected Open() {}
        public Open(EntityPlayer player, Container container) { super(player, container); }
    }
    public static class Close extends PlayerContainerEvent {
        protected Close() {}
        public Close(EntityPlayer player, Container container) { super(player, container); }
    }
}
