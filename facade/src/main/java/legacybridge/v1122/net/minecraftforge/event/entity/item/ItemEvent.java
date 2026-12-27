package legacybridge.v1122.net.minecraftforge.event.entity.item;

/** Forge 1.12.2: something about a dropped item. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemEvent extends legacybridge.v1122.net.minecraftforge.event.entity.EntityEvent {
    protected ItemEvent() {}
    public ItemEvent(legacybridge.v1122.net.minecraft.entity.item.EntityItem item) { super(item); }
    public legacybridge.v1122.net.minecraft.entity.item.EntityItem getEntityItem() { return (legacybridge.v1122.net.minecraft.entity.item.EntityItem) getEntity(); }
}
