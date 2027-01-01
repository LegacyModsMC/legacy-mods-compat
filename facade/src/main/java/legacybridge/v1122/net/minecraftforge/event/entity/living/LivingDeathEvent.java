package legacybridge.v1122.net.minecraftforge.event.entity.living;

import legacybridge.v1122.net.minecraft.util.DamageSource;

/** Forge's death event; cancelling it means the entity doesn't die. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class LivingDeathEvent extends LivingEvent {
    private DamageSource source;
    public LivingDeathEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, DamageSource source) { super(entity); this.source = source; }
    protected LivingDeathEvent() {}
    public DamageSource getSource() { return source; }
}
