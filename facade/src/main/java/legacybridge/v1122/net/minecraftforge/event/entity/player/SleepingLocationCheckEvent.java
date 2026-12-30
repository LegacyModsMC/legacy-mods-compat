// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.event.entity.player;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.HasResult
public class SleepingLocationCheckEvent extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerEvent {
    protected SleepingLocationCheckEvent() {}
    private legacybridge.v1122.net.minecraft.util.math.BlockPos sleepingLocation;
    public SleepingLocationCheckEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { super(player); sleepingLocation = pos; }
    public legacybridge.v1122.net.minecraft.util.math.BlockPos getSleepingLocation() { return sleepingLocation; }
}
