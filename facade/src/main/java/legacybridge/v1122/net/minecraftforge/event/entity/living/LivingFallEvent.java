package legacybridge.v1122.net.minecraftforge.event.entity.living;

/** Forge's fall event: posted from NeoForge's LivingFallEvent (backend LegacyFall); cancelling it means no fall damage. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class LivingFallEvent extends legacybridge.v1122.net.minecraftforge.event.entity.living.LivingEvent {
    private final legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity;
    private float distance;
    private float damageMultiplier;

    public LivingFallEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, float distance, float damageMultiplier) {
        this.entity = entity; this.distance = distance; this.damageMultiplier = damageMultiplier;
    }
    public float getDistance() { return distance; }
    public void setDistance(float p0) { distance = p0; }
    public float getDamageMultiplier() { return damageMultiplier; }
    public void setDamageMultiplier(float p0) { damageMultiplier = p0; }
    @Override public legacybridge.v1122.net.minecraft.entity.EntityLivingBase getEntityLiving() { return entity; }
    @Override public legacybridge.v1122.net.minecraft.entity.Entity getEntity() { return entity; }
    protected LivingFallEvent() { this(null, 0F, 1F); }
}
