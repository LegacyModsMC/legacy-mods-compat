package legacybridge.v1122.net.minecraftforge.event.entity.player;

/** Forge's experience orb pickup: handlers may take from the orb (Tinkers' mending moss). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class PlayerPickupXpEvent extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerEvent {
    private legacybridge.v1122.net.minecraft.entity.item.EntityXPOrb orb;
    public PlayerPickupXpEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.entity.item.EntityXPOrb orb) { super(player); this.orb = orb; }
    protected PlayerPickupXpEvent() {}
    public legacybridge.v1122.net.minecraft.entity.item.EntityXPOrb getOrb() { return orb; }
}
