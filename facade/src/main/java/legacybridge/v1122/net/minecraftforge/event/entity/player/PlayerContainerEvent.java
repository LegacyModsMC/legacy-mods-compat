// Started as a GENERATED STUB (tools/stubgen); Forge 1.12.2's window open/close events, posted when the bridge opens a legacy window.
package legacybridge.v1122.net.minecraftforge.event.entity.player;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PlayerContainerEvent extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerEvent {
    private final legacybridge.v1122.net.minecraft.inventory.Container container;
    public legacybridge.v1122.net.minecraft.inventory.Container getContainer() { return container; }
    protected PlayerContainerEvent() { container = null; }
    public PlayerContainerEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.inventory.Container container) { super(player); this.container = container; }

    public static class Open extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerContainerEvent {
        protected Open() {}
        public Open(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.inventory.Container container) { super(player, container); }
    }
    public static class Close extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerContainerEvent {
        protected Close() {}
        public Close(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.inventory.Container container) { super(player, container); }
    }
}
