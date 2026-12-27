// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.event.entity.player;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityItemPickupEvent extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerEvent {
    private legacybridge.v1122.net.minecraft.entity.item.EntityItem item;
    public legacybridge.v1122.net.minecraft.entity.item.EntityItem getItem() { return item; }
    protected EntityItemPickupEvent() {}
    public EntityItemPickupEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.entity.item.EntityItem item) { super(player); this.item = item; }
    @Override public boolean isCancelable() { return true; }
}
