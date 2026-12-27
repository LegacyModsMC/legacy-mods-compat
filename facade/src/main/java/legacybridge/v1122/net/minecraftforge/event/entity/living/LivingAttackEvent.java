package legacybridge.v1122.net.minecraftforge.event.entity.living;

/** Forge's attack event: before a hit is looked at; cancelling it means no hit. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class LivingAttackEvent extends legacybridge.v1122.net.minecraftforge.event.entity.living.LivingEvent {
    private legacybridge.v1122.net.minecraft.util.DamageSource source;
    private float amount;
    public LivingAttackEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, legacybridge.v1122.net.minecraft.util.DamageSource source, float amount) { super(entity); this.source = source; this.amount = amount; }
    protected LivingAttackEvent() {}
    public legacybridge.v1122.net.minecraft.util.DamageSource getSource() { return source; }
    public float getAmount() { return amount; }
}
