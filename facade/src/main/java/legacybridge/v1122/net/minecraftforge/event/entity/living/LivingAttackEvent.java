package legacybridge.v1122.net.minecraftforge.event.entity.living;

import legacybridge.v1122.net.minecraft.util.DamageSource;

/** Forge's attack event: before a hit is looked at; cancelling it means no hit. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class LivingAttackEvent extends LivingEvent {
    private DamageSource source;
    private float amount;
    public LivingAttackEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, DamageSource source, float amount) { super(entity); this.source = source; this.amount = amount; }
    protected LivingAttackEvent() {}
    public DamageSource getSource() { return source; }
    public float getAmount() { return amount; }
}
