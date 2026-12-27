// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21/K26: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAILeapAtTarget extends EntityAIBase {
    private final legacybridge.v1122.net.minecraft.entity.EntityLiving leaper;
    private legacybridge.v1122.net.minecraft.entity.EntityLivingBase target;
    private final float leapMotionY;
    public EntityAILeapAtTarget(legacybridge.v1122.net.minecraft.entity.EntityLiving leaper, float motionY) { this.leaper = leaper; leapMotionY = motionY; func_75248_a(5); }
    protected EntityAILeapAtTarget() { this(null, 0F); }
    @Override public boolean func_75250_a() {
        target = leaper.func_70638_az();
        if (target == null) return false;
        double d = leaper.func_70068_e(target);
        return d >= 4D && d <= 16D && leaper.field_70122_E && leaper.func_70681_au().nextInt(5) == 0;
    }
    @Override public boolean func_75253_b() { return !leaper.field_70122_E; }
    @Override public void func_75249_e() {
        double dx = target.field_70165_t - leaper.field_70165_t, dz = target.field_70161_v - leaper.field_70161_v, f = Math.sqrt(dx * dx + dz * dz);
        if (f >= 1.0E-4D) { leaper.field_70159_w += dx / f * 0.5D * 0.8D + leaper.field_70159_w * 0.2D; leaper.field_70179_y += dz / f * 0.5D * 0.8D + leaper.field_70179_y * 0.2D; }
        leaper.field_70181_x = leapMotionY;
    }
}
