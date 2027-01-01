package legacybridge.v1122.net.minecraftforge.event.entity.item;

import legacybridge.v1122.net.minecraft.entity.item.EntityItem;

/** Forge 1.12.2: something about a dropped item. */
public class ItemEvent extends legacybridge.v1122.net.minecraftforge.event.entity.EntityEvent {
    protected ItemEvent() {}
    public ItemEvent(EntityItem item) { super(item); }
    public EntityItem getEntityItem() { return (EntityItem) getEntity(); }
}
