// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.event.entity.player;

/** Forge 1.12.2: a hoe is used on a block; cancelled = nothing happens, ALLOW = the handler did it (the hoe wears by one). */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.HasResult
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class UseHoeEvent extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerEvent {
    private legacybridge.v1122.net.minecraft.item.ItemStack current;
    private legacybridge.v1122.net.minecraft.world.World world;
    private legacybridge.v1122.net.minecraft.util.math.BlockPos pos;
    public UseHoeEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.item.ItemStack current, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        super(player); this.current = current; this.world = world; this.pos = pos;
    }
    protected UseHoeEvent() {}
    public legacybridge.v1122.net.minecraft.item.ItemStack getCurrent() { return current; }
    public legacybridge.v1122.net.minecraft.world.World getWorld() { return world; }
    public legacybridge.v1122.net.minecraft.util.math.BlockPos getPos() { return pos; }
}
