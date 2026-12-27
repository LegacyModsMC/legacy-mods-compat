package legacybridge.v1122.net.minecraftforge.event.entity.living;

/** Forge's hurt event: the damage before armour takes its part. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class LivingHurtEvent extends legacybridge.v1122.net.minecraftforge.event.entity.living.LivingEvent {
    private legacybridge.v1122.net.minecraft.util.DamageSource source;
    private float amount;
    public LivingHurtEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, legacybridge.v1122.net.minecraft.util.DamageSource source, float amount) { super(entity); this.source = source; this.amount = amount; }
    protected LivingHurtEvent() {}
    public legacybridge.v1122.net.minecraft.util.DamageSource getSource() { return source; }
    public float getAmount() { return amount; }
    public void setAmount(float p0) { amount = p0; }
}
