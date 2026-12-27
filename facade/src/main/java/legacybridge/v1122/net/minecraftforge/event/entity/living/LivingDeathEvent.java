package legacybridge.v1122.net.minecraftforge.event.entity.living;

/** Forge's death event; cancelling it means the entity doesn't die. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class LivingDeathEvent extends legacybridge.v1122.net.minecraftforge.event.entity.living.LivingEvent {
    private legacybridge.v1122.net.minecraft.util.DamageSource source;
    public LivingDeathEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, legacybridge.v1122.net.minecraft.util.DamageSource source) { super(entity); this.source = source; }
    protected LivingDeathEvent() {}
    public legacybridge.v1122.net.minecraft.util.DamageSource getSource() { return source; }
}
