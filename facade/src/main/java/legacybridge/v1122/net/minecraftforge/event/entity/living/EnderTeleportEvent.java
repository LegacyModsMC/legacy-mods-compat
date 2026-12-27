package legacybridge.v1122.net.minecraftforge.event.entity.living;

/** Forge 1.12.2: an enderman, shulker or pearl thrower is about to teleport. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EnderTeleportEvent extends LivingEvent {
    private double targetX, targetY, targetZ;
    private float attackDamage;
    protected EnderTeleportEvent() {}
    public EnderTeleportEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, double targetX, double targetY, double targetZ, float attackDamage) {
        super(entity);
        this.targetX = targetX; this.targetY = targetY; this.targetZ = targetZ; this.attackDamage = attackDamage;
    }
    public double getTargetX() { return targetX; }
    public void setTargetX(double v) { targetX = v; }
    public double getTargetY() { return targetY; }
    public void setTargetY(double v) { targetY = v; }
    public double getTargetZ() { return targetZ; }
    public void setTargetZ(double v) { targetZ = v; }
    public float getAttackDamage() { return attackDamage; }
    public void setAttackDamage(float v) { attackDamage = v; }
}
