// 1.12.2 FillBucketEvent, posted by the bridge (LegacyInteract).
package legacybridge.v1122.net.minecraftforge.event.entity.player;

import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.util.math.RayTraceResult;
import legacybridge.v1122.net.minecraft.world.World;

@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.HasResult
public class FillBucketEvent extends PlayerEvent {
    private ItemStack current, filled;
    private World world;
    private RayTraceResult target;
    public FillBucketEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, ItemStack current, World world, RayTraceResult target) {
        super(player);
        this.current = current; this.world = world; this.target = target;
    }
    protected FillBucketEvent() {}
    public ItemStack getEmptyBucket() { return current; }
    public World getWorld() { return world; }
    public RayTraceResult getTarget() { return target; }
    public ItemStack getFilledBucket() { return filled; }
    public void setFilledBucket(ItemStack bucket) { filled = bucket; }
}
