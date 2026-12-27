// 1.12.2 FillBucketEvent, posted by the bridge (LegacyInteract).
package legacybridge.v1122.net.minecraftforge.event.entity.player;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.HasResult
public class FillBucketEvent extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerEvent {
    private legacybridge.v1122.net.minecraft.item.ItemStack current, filled;
    private legacybridge.v1122.net.minecraft.world.World world;
    private legacybridge.v1122.net.minecraft.util.math.RayTraceResult target;
    public FillBucketEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.item.ItemStack current, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.RayTraceResult target) {
        super(player);
        this.current = current; this.world = world; this.target = target;
    }
    protected FillBucketEvent() {}
    public legacybridge.v1122.net.minecraft.item.ItemStack getEmptyBucket() { return current; }
    public legacybridge.v1122.net.minecraft.world.World getWorld() { return world; }
    public legacybridge.v1122.net.minecraft.util.math.RayTraceResult getTarget() { return target; }
    public legacybridge.v1122.net.minecraft.item.ItemStack getFilledBucket() { return filled; }
    public void setFilledBucket(legacybridge.v1122.net.minecraft.item.ItemStack bucket) { filled = bucket; }
}
