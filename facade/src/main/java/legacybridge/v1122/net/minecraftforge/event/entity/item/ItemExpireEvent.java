package legacybridge.v1122.net.minecraftforge.event.entity.item;

/** Forge 1.12.2: a dropped item is about to vanish; cancelled, it lives extraLife ticks more. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemExpireEvent extends ItemEvent {
    private int extraLife;
    protected ItemExpireEvent() {}
    public ItemExpireEvent(legacybridge.v1122.net.minecraft.entity.item.EntityItem item, int extraLife) { super(item); this.extraLife = extraLife; }
    public int getExtraLife() { return extraLife; }
    public void setExtraLife(int extraLife) { this.extraLife = extraLife; }
}
