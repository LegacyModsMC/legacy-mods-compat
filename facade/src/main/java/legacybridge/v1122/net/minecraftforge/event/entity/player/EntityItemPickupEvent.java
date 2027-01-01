package legacybridge.v1122.net.minecraftforge.event.entity.player;

import legacybridge.v1122.net.minecraft.entity.item.EntityItem;

public class EntityItemPickupEvent extends PlayerEvent {
    private EntityItem item;
    public EntityItem getItem() { return item; }
    protected EntityItemPickupEvent() {}
    public EntityItemPickupEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, EntityItem item) { super(player); this.item = item; }
    @Override public boolean isCancelable() { return true; }
}
