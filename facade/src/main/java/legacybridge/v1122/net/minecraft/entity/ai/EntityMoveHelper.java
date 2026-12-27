// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityMoveHelper {
    public legacybridge.v1122.net.minecraft.entity.EntityLiving field_75648_a; // entity
    public double field_75646_b, field_75647_c, field_75644_d; // posX, posY, posZ
    public double field_75645_e; // speed
    public legacybridge.v1122.net.minecraft.entity.ai.EntityMoveHelper.Action field_188491_h = Action.WAIT;
    public EntityMoveHelper(legacybridge.v1122.net.minecraft.entity.EntityLiving entity) {
        field_75648_a = entity;
        field_75646_b = entity.field_70165_t; field_75647_c = entity.field_70163_u; field_75644_d = entity.field_70161_v;
    }
    protected EntityMoveHelper() {}
    /** isUpdating */
    public boolean func_75640_a() { return field_188491_h == Action.MOVE_TO; }
    /** getSpeed */
    public double func_75638_b() { return field_75645_e; }
    /** setMoveTo */
    public void func_75642_a(double x, double y, double z, double speed) { field_75646_b = x; field_75647_c = y; field_75644_d = z; field_75645_e = speed; field_188491_h = Action.MOVE_TO; }
    /** strafe */
    public void func_188488_a(float forward, float strafe) { field_188491_h = Action.STRAFE; field_188489_f = forward; field_188490_g = strafe; field_75645_e = 0.25D; field_75648_a.field_191988_bg = forward; field_75648_a.field_70702_br = strafe; }
    /** onUpdateMoveHelper: walk toward the point (turning at most 90 degrees a tick) and jump when blocked */
    public void func_75641_c() {
        var e = field_75648_a;
        if (field_188491_h == Action.STRAFE) { field_188491_h = Action.WAIT; return; }
        if (field_188491_h == Action.MOVE_TO) {
            field_188491_h = Action.WAIT;
            double dx = field_75646_b - e.field_70165_t, dz = field_75644_d - e.field_70161_v, dy = field_75647_c - e.field_70163_u;
            if (dx * dx + dy * dy + dz * dz < 2.5E-7) { e.field_191988_bg = 0F; return; }
            float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx))) - 90F;
            e.field_70177_z = func_75639_a(e.field_70177_z, yaw, 90F);
            e.func_70659_e((float) (field_75645_e * e.func_110148_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111263_d).func_111126_e()));
            if (dy > e.field_70138_W && dx * dx + dz * dz < Math.max(1F, e.field_70130_N)) e.field_70703_bu = true; // jump up a step
        } else e.field_191988_bg = 0F;
    }
    /** limitAngle */
    protected float func_75639_a(float from, float to, float max) {
        float d = ((to - from) % 360F + 540F) % 360F - 180F;
        return from + Math.max(-max, Math.min(max, d));
    }
    public enum Action { WAIT, MOVE_TO, STRAFE, JUMPING; }
    // ---- added by tools/stubgen --merge
    public double func_179917_d() {
        return field_75646_b; // getX
    }
    public double func_179919_e() {
        return field_75647_c; // getY
    }
    public double func_179918_f() {
        return field_75644_d; // getZ
    }
    // ---- added by tools/stubgen --merge
    public float field_188489_f;
    public float field_188490_g;
}
