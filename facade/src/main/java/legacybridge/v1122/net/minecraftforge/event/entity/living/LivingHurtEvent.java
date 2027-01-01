package legacybridge.v1122.net.minecraftforge.event.entity.living;

import legacybridge.v1122.net.minecraft.util.DamageSource;

/** Forge's hurt event: the damage before armour takes its part. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class LivingHurtEvent extends LivingEvent {
    private DamageSource source;
    private float amount;
    public LivingHurtEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, DamageSource source, float amount) { super(entity); this.source = source; this.amount = amount; }
    protected LivingHurtEvent() {}
    public DamageSource getSource() { return source; }
    public float getAmount() { return amount; }
    public void setAmount(float p0) { amount = p0; }
}
