package legacybridge.v1122.net.minecraftforge.event.entity.player;

import legacybridge.v1122.net.minecraft.entity.Entity;

/** Forge's event of a player hitting an entity; cancelling it means no hit. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class AttackEntityEvent extends PlayerEvent {
    private Entity target;
    public AttackEntityEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, Entity target) { super(player); this.target = target; }
    protected AttackEntityEvent() {}
    public Entity getTarget() { return target; }
}
