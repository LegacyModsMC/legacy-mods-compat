// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.event.entity.player;

import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;

/** Forge 1.12.2: a hoe is used on a block; cancelled = nothing happens, ALLOW = the handler did it (the hoe wears by one). */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.HasResult
public class UseHoeEvent extends PlayerEvent {
    private ItemStack current;
    private World world;
    private BlockPos pos;
    public UseHoeEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, ItemStack current, World world, BlockPos pos) {
        super(player); this.current = current; this.world = world; this.pos = pos;
    }
    protected UseHoeEvent() {}
    public ItemStack getCurrent() { return current; }
    public World getWorld() { return world; }
    public BlockPos getPos() { return pos; }
}
