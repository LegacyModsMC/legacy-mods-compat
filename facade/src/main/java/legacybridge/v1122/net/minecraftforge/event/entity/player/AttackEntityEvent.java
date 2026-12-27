package legacybridge.v1122.net.minecraftforge.event.entity.player;

/** Forge's event of a player hitting an entity; cancelling it means no hit. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class AttackEntityEvent extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerEvent {
    private legacybridge.v1122.net.minecraft.entity.Entity target;
    public AttackEntityEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.entity.Entity target) { super(player); this.target = target; }
    protected AttackEntityEvent() {}
    public legacybridge.v1122.net.minecraft.entity.Entity getTarget() { return target; }
}
