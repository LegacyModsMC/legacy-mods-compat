package legacybridge.v1122.net.minecraftforge.event.entity.item;

/** Forge 1.12.2: a player threw an item; cancelled, it is gone. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemTossEvent extends ItemEvent {
    private legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player;
    protected ItemTossEvent() {}
    public ItemTossEvent(legacybridge.v1122.net.minecraft.entity.item.EntityItem item, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { super(item); this.player = player; }
    public legacybridge.v1122.net.minecraft.entity.player.EntityPlayer getPlayer() { return player; }
}
