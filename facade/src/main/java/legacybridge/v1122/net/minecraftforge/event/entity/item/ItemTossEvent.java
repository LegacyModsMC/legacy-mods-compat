package legacybridge.v1122.net.minecraftforge.event.entity.item;

import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;

/** Forge 1.12.2: a player threw an item; cancelled, it is gone. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class ItemTossEvent extends ItemEvent {
    private EntityPlayer player;
    protected ItemTossEvent() {}
    public ItemTossEvent(legacybridge.v1122.net.minecraft.entity.item.EntityItem item, EntityPlayer player) { super(item); this.player = player; }
    public EntityPlayer getPlayer() { return player; }
}
