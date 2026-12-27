// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.client.event;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class InputUpdateEvent extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerEvent {
    private legacybridge.v1122.net.minecraft.util.MovementInput input;
    public InputUpdateEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.MovementInput input) { super(player); this.input = input; }
    public legacybridge.v1122.net.minecraft.util.MovementInput getMovementInput() { return input; }
    protected InputUpdateEvent() {}
}
