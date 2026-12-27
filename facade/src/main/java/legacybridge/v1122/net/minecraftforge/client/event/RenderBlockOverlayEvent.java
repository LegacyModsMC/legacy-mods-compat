// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.client.event;

import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;

/** Before the fire, the block or the water over the player's view is drawn; cancelled: it isn't. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class RenderBlockOverlayEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private EntityPlayer player;
    private OverlayType type;
    public RenderBlockOverlayEvent(EntityPlayer player, OverlayType type) { this.player = player; this.type = type; }
    protected RenderBlockOverlayEvent() {}
    public EntityPlayer getPlayer() { return player; }
    public OverlayType getOverlayType() { return type; }
    public enum OverlayType {
        FIRE, BLOCK, WATER;
    }
}
