package legacybridge.v1122.net.minecraftforge.event.entity.player;

/** Forge's drops event of a dying player: the inventory is in the list. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class PlayerDropsEvent extends legacybridge.v1122.net.minecraftforge.event.entity.living.LivingDropsEvent {
    public PlayerDropsEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer entity, legacybridge.v1122.net.minecraft.util.DamageSource source, java.util.List drops, boolean recentlyHit) { super(entity, source, drops, 0, recentlyHit); }
    protected PlayerDropsEvent() {}
    public legacybridge.v1122.net.minecraft.entity.player.EntityPlayer getEntityPlayer() { return (legacybridge.v1122.net.minecraft.entity.player.EntityPlayer) getEntityLiving(); }
}
