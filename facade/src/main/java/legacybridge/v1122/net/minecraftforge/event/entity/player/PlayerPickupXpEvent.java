package legacybridge.v1122.net.minecraftforge.event.entity.player;

import legacybridge.v1122.net.minecraft.entity.item.EntityXPOrb;

/** Forge's experience orb pickup: handlers may take from the orb (Tinkers' mending moss). */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class PlayerPickupXpEvent extends PlayerEvent {
    private EntityXPOrb orb;
    public PlayerPickupXpEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, EntityXPOrb orb) { super(player); this.orb = orb; }
    protected PlayerPickupXpEvent() {}
    public EntityXPOrb getOrb() { return orb; }
}
