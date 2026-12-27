// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityLookHelper {
    public final legacybridge.v1122.net.minecraft.entity.EntityLiving entity;
    public double x, y, z;
    public float deltaYaw, deltaPitch;
    public boolean looking;
    public EntityLookHelper(legacybridge.v1122.net.minecraft.entity.EntityLiving entity) { this.entity = entity; }
    protected EntityLookHelper() { this(null); }
    /** setLookPositionWithEntity */
    public void func_75651_a(legacybridge.v1122.net.minecraft.entity.Entity target, float yawSpeed, float pitchSpeed) {
        func_75650_a(target.field_70165_t, target instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase ? target.field_70163_u + target.func_70047_e() : (target.func_174813_aQ().field_72338_b + target.func_174813_aQ().field_72337_e) / 2D, target.field_70161_v, yawSpeed, pitchSpeed);
    }
    /** setLookPosition */
    public void func_75650_a(double x, double y, double z, float yawSpeed, float pitchSpeed) {
        this.x = x; this.y = y; this.z = z; deltaYaw = yawSpeed; deltaPitch = pitchSpeed; looking = true;
    }
    /** onUpdateLook: turn the head toward the point */
    public void func_75649_a() {
        if (!looking) return;
        looking = false;
        double dx = x - entity.field_70165_t, dz = z - entity.field_70161_v, dy = y - (entity.field_70163_u + entity.func_70047_e());
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx))) - 90F, pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        entity.field_70125_A = turn(entity.field_70125_A, pitch, deltaPitch);
        entity.field_70177_z = turn(entity.field_70177_z, yaw, deltaYaw);
    }
    public static float turn(float from, float to, float max) { float d = ((to - from) % 360F + 540F) % 360F - 180F; return from + Math.max(-max, Math.min(max, d)); }
    /** getIsLooking */
    public boolean func_180424_b() { return looking; }
    public double func_180423_e() { return x; }
    public double func_180422_f() { return y; }
    public double func_180421_g() { return z; }
}
