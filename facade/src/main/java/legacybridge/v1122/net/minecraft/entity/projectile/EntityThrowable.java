// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2's EntityThrowable: thrown from a thrower, flies
// with gravity, stops at the first block or entity on its path and calls onImpact (ProjectE's lens and element projectiles).
package legacybridge.v1122.net.minecraft.entity.projectile;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class EntityThrowable extends legacybridge.v1122.net.minecraft.entity.Entity implements legacybridge.v1122.net.minecraft.entity.IProjectile {
    protected legacybridge.v1122.net.minecraft.entity.EntityLivingBase field_70192_c; // thrower
    private String field_85053_h; // throwerName
    private legacybridge.v1122.net.minecraft.entity.Entity field_184539_ar; // ignoreEntity
    private int field_184540_as; // ignoreTime
    public int field_70191_b; // throwableShake

    public EntityThrowable(legacybridge.v1122.net.minecraft.world.World world) {
        super(world);
        func_70105_a(0.25F, 0.25F);
    }
    public EntityThrowable(legacybridge.v1122.net.minecraft.world.World world, double x, double y, double z) {
        this(world);
        func_70107_b(x, y, z);
    }
    public EntityThrowable(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.EntityLivingBase thrower) {
        this(world, thrower.field_70165_t, thrower.field_70163_u + thrower.func_70047_e() - 0.1F, thrower.field_70161_v);
        field_70192_c = thrower;
        func_184538_a(thrower, thrower.field_70125_A, thrower.field_70177_z, 0.0F, 1.5F, 1.0F);
    }
    protected EntityThrowable() {}

    /** shoot(thrower, pitch, yaw, pitchOffset, velocity, inaccuracy): from where it looks, plus the thrower's own motion. */
    public void func_184538_a(legacybridge.v1122.net.minecraft.entity.Entity thrower, float pitch, float yaw, float pitchOffset, float velocity, float inaccuracy) {
        float x = -(float) Math.sin(yaw * 0.017453292F) * (float) Math.cos(pitch * 0.017453292F);
        float y = -(float) Math.sin((pitch + pitchOffset) * 0.017453292F);
        float z = (float) Math.cos(yaw * 0.017453292F) * (float) Math.cos(pitch * 0.017453292F);
        func_70186_c(x, y, z, velocity, inaccuracy);
        field_70159_w += thrower.field_70159_w;
        field_70179_y += thrower.field_70179_y;
        if (!thrower.field_70122_E) field_70181_x += thrower.field_70181_x;
    }
    /** shoot(x, y, z, velocity, inaccuracy) */
    public void func_70186_c(double x, double y, double z, float velocity, float inaccuracy) {
        float len = (float) Math.sqrt(x * x + y * y + z * z);
        if (len == 0) return;
        java.util.Random r = field_70146_Z;
        x = x / len + r.nextGaussian() * 0.0075D * inaccuracy;
        y = y / len + r.nextGaussian() * 0.0075D * inaccuracy;
        z = z / len + r.nextGaussian() * 0.0075D * inaccuracy;
        field_70159_w = x * velocity; field_70181_x = y * velocity; field_70179_y = z * velocity;
        float f = (float) Math.sqrt(x * x + z * z);
        field_70177_z = (float) (Math.atan2(x, z) * 57.29577951308232D);
        field_70125_A = (float) (Math.atan2(y, f) * 57.29577951308232D);
        field_70126_B = field_70177_z; field_70127_C = field_70125_A;
    }
    /** gravity per tick */
    protected float func_70185_h() { return 0.03F; }
    /** onImpact: the subclass's */
    protected void func_70184_a(legacybridge.v1122.net.minecraft.util.math.RayTraceResult hit) {}

    /** onUpdate: moves along its motion; the first block or entity on the way is the impact. shortcut: no water slowdown/bubbles, no portals, no rotation smoothing. */
    @Override public void func_70071_h_() {
        super.func_70071_h_();
        if (field_70191_b > 0) --field_70191_b;
        var from = new legacybridge.v1122.net.minecraft.util.math.Vec3d(field_70165_t, field_70163_u, field_70161_v);
        var to = new legacybridge.v1122.net.minecraft.util.math.Vec3d(field_70165_t + field_70159_w, field_70163_u + field_70181_x, field_70161_v + field_70179_y);
        var hit = field_70170_p.func_72933_a(from, to);
        if (hit != null) to = new legacybridge.v1122.net.minecraft.util.math.Vec3d(hit.field_72307_f.field_72450_a, hit.field_72307_f.field_72448_b, hit.field_72307_f.field_72449_c);
        if (!field_70170_p.field_72995_K) {
            legacybridge.v1122.net.minecraft.entity.Entity nearest = null;
            double best = 0;
            boolean touching = false;
            var list = field_70170_p.func_72839_b(this, func_174813_aQ().func_72321_a(field_70159_w, field_70181_x, field_70179_y).func_186662_g(1.0D));
            for (Object o : list) {
                var e = (legacybridge.v1122.net.minecraft.entity.Entity) o;
                if (!e.func_70067_L()) continue;
                if (e == field_184539_ar) touching = true;
                else if (field_70192_c != null && field_70173_aa < 2 && field_184539_ar == null) { field_184539_ar = e; touching = true; }
                else {
                    touching = false;
                    var r = e.func_174813_aQ().func_186662_g(0.3D).func_72327_a(from, to);
                    if (r != null) {
                        double d = from.func_72436_e(r.field_72307_f);
                        if (d < best || best == 0) { nearest = e; best = d; }
                    }
                }
            }
            if (field_184539_ar != null) { if (touching) field_184540_as = 2; else if (field_184540_as-- <= 0) field_184539_ar = null; }
            if (nearest != null) hit = new legacybridge.v1122.net.minecraft.util.math.RayTraceResult(nearest);
        }
        if (hit != null && !legacybridge.v1122.net.minecraftforge.event.ForgeEventFactory.onProjectileImpact(this, hit)) func_70184_a(hit);
        if (field_70128_L) return;
        field_70165_t += field_70159_w; field_70163_u += field_70181_x; field_70161_v += field_70179_y;
        float f = (float) Math.sqrt(field_70159_w * field_70159_w + field_70179_y * field_70179_y);
        field_70177_z = (float) (Math.atan2(field_70159_w, field_70179_y) * 57.29577951308232D);
        field_70125_A = (float) (Math.atan2(field_70181_x, f) * 57.29577951308232D);
        field_70159_w *= 0.99F; field_70181_x *= 0.99F; field_70179_y *= 0.99F;
        if (!func_189652_ae()) field_70181_x -= func_70185_h();
        func_70107_b(field_70165_t, field_70163_u, field_70161_v);
    }

    public void func_70014_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        String name = field_85053_h;
        if ((name == null || name.isEmpty()) && field_70192_c instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer) name = field_70192_c.func_70005_c_();
        nbt.func_74778_a("ownerName", name == null ? "" : name);
    }
    public void func_70037_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        field_70192_c = null;
        field_85053_h = nbt.func_74779_i("ownerName");
        if (field_85053_h != null && field_85053_h.isEmpty()) field_85053_h = null;
    }
    /** getThrower. shortcut: one remembered only by name (after a reload) is not looked up again; null until a mod needs it */
    public legacybridge.v1122.net.minecraft.entity.EntityLivingBase func_85052_h() { return field_70192_c; }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.entity.Entity field_184539_c;
    public boolean func_70112_a(double p0) {
        legacybridge.facade.Stub.hit("EntityThrowable.func_70112_a(D)Z");
        return false;
    }
}
