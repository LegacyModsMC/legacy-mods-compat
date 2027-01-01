package legacybridge.v1122.net.minecraftforge.client.event;

import legacybridge.v1122.net.minecraft.util.MovementInput;

public class InputUpdateEvent extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerEvent {
    private MovementInput input;
    public InputUpdateEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, MovementInput input) { super(player); this.input = input; }
    public MovementInput getMovementInput() { return input; }
    protected InputUpdateEvent() {}
}
