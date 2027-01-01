package legacybridge.v1122.net.minecraftforge.event.entity.player;

import legacybridge.v1122.net.minecraft.util.math.BlockPos;

@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.HasResult
public class SleepingLocationCheckEvent extends PlayerEvent {
    protected SleepingLocationCheckEvent() {}
    private BlockPos sleepingLocation;
    public SleepingLocationCheckEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, BlockPos pos) { super(player); sleepingLocation = pos; }
    public BlockPos getSleepingLocation() { return sleepingLocation; }
}
