// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity.projectile;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class EntityArrow extends legacybridge.v1122.net.minecraft.entity.Entity implements legacybridge.v1122.net.minecraft.entity.IProjectile {
    public legacybridge.v1122.net.minecraft.entity.Entity field_70250_c;
    protected EntityArrow() {}
    public EntityArrow(legacybridge.v1122.net.minecraft.world.World world) {
        super(world);
        func_70105_a(0.5F, 0.5F); // setSize, as 1.12.2
        field_70251_a = PickupStatus.DISALLOWED;
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.entity.projectile.EntityArrow.PickupStatus field_70251_a;
    public enum PickupStatus {
        DISALLOWED, ALLOWED, CREATIVE_ONLY;
    }
    // ---- added by tools/stubgen --merge
    public int field_145791_d;
    public int field_145792_e;
    public int field_145789_f;
    public legacybridge.v1122.net.minecraft.block.Block field_145790_g;
    public int field_70253_h;
    public boolean field_70254_i;
    public int field_184552_b;
    public int field_70249_b;
    public int field_70252_j;
    public int field_70257_an;
    public double field_70255_ao = 2.0D; // damage
    private boolean legacyBridgeCritical;
    public EntityArrow(legacybridge.v1122.net.minecraft.world.World world, double x, double y, double z) {
        this(world);
        func_70107_b(x, y, z);
    }
    public EntityArrow(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.EntityLivingBase shooter) {
        this(world, shooter.field_70165_t, shooter.field_70163_u + shooter.func_70047_e() - 0.1F, shooter.field_70161_v);
        field_70250_c = shooter;
        if (shooter instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer) field_70251_a = PickupStatus.ALLOWED;
    }
    private int legacyBridgeKnockback;
    /** writeEntityToNBT: where it is stuck, whether it can be picked up, what it does */
    @Override public void func_70014_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        nbt.func_74768_a("xTile", field_145791_d); nbt.func_74768_a("yTile", field_145792_e); nbt.func_74768_a("zTile", field_145789_f);
        nbt.func_74777_a("life", (short) field_70252_j);
        if (field_145790_g != null && field_145790_g.getRegistryName() != null) nbt.func_74778_a("inTile", field_145790_g.getRegistryName().toString());
        nbt.func_74774_a("inData", (byte) field_70253_h);
        nbt.func_74774_a("shake", (byte) field_70249_b);
        nbt.func_74757_a("inGround", field_70254_i);
        nbt.func_74774_a("pickup", (byte) field_70251_a.ordinal());
        nbt.func_74780_a("damage", field_70255_ao);
        nbt.func_74757_a("crit", func_70241_g());
    }
    /** readEntityFromNBT */
    @Override public void func_70037_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        field_145791_d = nbt.func_74762_e("xTile"); field_145792_e = nbt.func_74762_e("yTile"); field_145789_f = nbt.func_74762_e("zTile");
        field_70252_j = nbt.func_74765_d("life");
        if (nbt.func_74764_b("inTile")) field_145790_g = legacybridge.v1122.net.minecraft.block.Block.func_149684_b(nbt.func_74779_i("inTile"));
        field_70253_h = nbt.func_74771_c("inData") & 255;
        field_70249_b = nbt.func_74771_c("shake") & 255;
        field_70254_i = nbt.func_74767_n("inGround");
        field_70251_a = PickupStatus.values()[Math.min(2, Math.max(0, nbt.func_74771_c("pickup")))];
        if (nbt.func_150297_b("damage", 99)) field_70255_ao = nbt.func_74769_h("damage");
        func_70243_d(nbt.func_74767_n("crit"));
    }
    /** shoot(shooter, pitch, yaw, pitchOffset, velocity, inaccuracy) */
    public void func_184547_a(legacybridge.v1122.net.minecraft.entity.Entity shooter, float pitch, float yaw, float pitchOffset, float velocity, float inaccuracy) {
        float x = -(float) Math.sin(yaw * 0.017453292F) * (float) Math.cos(pitch * 0.017453292F);
        float y = -(float) Math.sin((pitch + pitchOffset) * 0.017453292F);
        float z = (float) Math.cos(yaw * 0.017453292F) * (float) Math.cos(pitch * 0.017453292F);
        func_70186_c(x, y, z, velocity, inaccuracy);
        field_70159_w += shooter.field_70159_w;
        field_70179_y += shooter.field_70179_y;
        if (!shooter.field_70122_E) field_70181_x += shooter.field_70181_x;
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
        field_70252_j = 0;
    }
    /**
     * onUpdate: flies with gravity and drag; the first block or entity on the way is hit (onHit). shortcut: no water
     * drag, piercing or hit sounds; add as mods need them.
     */
    @Override public void func_70071_h_() {
        super.func_70071_h_();
        if (field_70254_i) {
            if (field_70249_b > 0) --field_70249_b;
            if (field_145790_g != null && field_70170_p.func_180495_p(new legacybridge.v1122.net.minecraft.util.math.BlockPos(field_145791_d, field_145792_e, field_145789_f)).func_177230_c() != field_145790_g
                    && !field_70170_p.func_184143_b(func_174813_aQ().func_186662_g(0.05D))) { // the block it was stuck in is gone: it drops
                field_70254_i = false;
                field_70159_w = field_70181_x = field_70179_y = 0;
                field_70252_j = field_70257_an = 0;
                return;
            }
            field_184552_b++;
            if (++field_70252_j >= 1200) func_70106_y();
            return;
        }
        var from = new legacybridge.v1122.net.minecraft.util.math.Vec3d(field_70165_t, field_70163_u, field_70161_v);
        var to = new legacybridge.v1122.net.minecraft.util.math.Vec3d(field_70165_t + field_70159_w, field_70163_u + field_70181_x, field_70161_v + field_70179_y);
        var hit = field_70170_p.func_72933_a(from, to);
        if (hit != null) to = new legacybridge.v1122.net.minecraft.util.math.Vec3d(hit.field_72307_f.field_72450_a, hit.field_72307_f.field_72448_b, hit.field_72307_f.field_72449_c);
        var target = func_184551_a(from, to);
        if (target != null) hit = new legacybridge.v1122.net.minecraft.util.math.RayTraceResult(target);
        if (hit != null && !legacybridge.v1122.net.minecraftforge.event.ForgeEventFactory.legacyBridgeArrowImpact(this, hit)) {
            func_184549_a(hit);
            if (field_70128_L || field_70254_i || hit.field_72308_g != null) return;
        }
        field_70257_an++;
        field_70165_t += field_70159_w; field_70163_u += field_70181_x; field_70161_v += field_70179_y;
        float f = (float) Math.sqrt(field_70159_w * field_70159_w + field_70179_y * field_70179_y);
        field_70177_z = (float) (Math.atan2(field_70159_w, field_70179_y) * 57.29577951308232D);
        field_70125_A = (float) (Math.atan2(field_70181_x, f) * 57.29577951308232D);
        field_70159_w *= 0.99F; field_70181_x *= 0.99F; field_70179_y *= 0.99F;
        if (!func_189652_ae()) field_70181_x -= 0.05F;
        func_70107_b(field_70165_t, field_70163_u, field_70161_v);
    }
    /** findEntityOnPath: the nearest other entity on the way (not the shooter in the first ticks) */
    protected legacybridge.v1122.net.minecraft.entity.Entity func_184551_a(legacybridge.v1122.net.minecraft.util.math.Vec3d from, legacybridge.v1122.net.minecraft.util.math.Vec3d to) {
        legacybridge.v1122.net.minecraft.entity.Entity best = null;
        double bestD = 0;
        for (Object o : field_70170_p.func_72839_b(this, func_174813_aQ().func_72321_a(field_70159_w, field_70181_x, field_70179_y).func_186662_g(1.0D))) {
            var e = (legacybridge.v1122.net.minecraft.entity.Entity) o;
            if (!e.func_70067_L() || e == field_70250_c && field_70257_an < 5) continue;
            var r = e.func_174813_aQ().func_186662_g(0.3D).func_72327_a(from, to);
            if (r == null) continue;
            double d = from.func_72436_e(r.field_72307_f);
            if (d < bestD || bestD == 0) { best = e; bestD = d; }
        }
        return best;
    }
    /** arrowHit(living): a tipped arrow's effects */
    protected void func_184548_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase living) { }
    /** onCollideWithPlayer: a stuck arrow is picked up */
    public void func_70100_b_(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) {
        if (field_70170_p.field_72995_K || !field_70254_i || field_70249_b > 0) return;
        boolean take = field_70251_a == PickupStatus.ALLOWED || field_70251_a == PickupStatus.CREATIVE_ONLY && player.field_71075_bZ.field_75098_d;
        if (field_70251_a == PickupStatus.ALLOWED && !player.field_71071_by.func_70441_a(func_184550_j())) take = false;
        if (take) func_70106_y();
    }
    protected legacybridge.v1122.net.minecraft.item.ItemStack func_184550_j() {
        legacybridge.facade.Stub.hit("EntityArrow.func_184550_j()Lnet/minecraft/item/ItemStack;");
        return null;
    }
    public void func_70243_d(boolean critical) { legacyBridgeCritical = critical; }
    public boolean func_70241_g() { return legacyBridgeCritical; }
    // ---- added by tools/stubgen --merge
    public void func_70239_b(double damage) { field_70255_ao = damage; }
    // ---- added by tools/stubgen --merge
    public double func_70242_d() { return field_70255_ao; }
    public void func_70240_a(int knockback) { legacyBridgeKnockback = knockback; }
    // ---- added by tools/stubgen --merge
    /** onHit, as 1.12.2: speed times damage, half again if critical; a block holds the arrow */
    protected void func_184549_a(legacybridge.v1122.net.minecraft.util.math.RayTraceResult hit) {
        var entity = hit.field_72308_g;
        if (entity == null) {
            field_70165_t = hit.field_72307_f.field_72450_a; field_70163_u = hit.field_72307_f.field_72448_b; field_70161_v = hit.field_72307_f.field_72449_c;
            field_70159_w = field_70181_x = field_70179_y = 0;
            field_70254_i = true;
            if (hit.func_178782_a() != null) {
                field_145791_d = hit.func_178782_a().func_177958_n(); field_145792_e = hit.func_178782_a().func_177956_o(); field_145789_f = hit.func_178782_a().func_177952_p();
                field_145790_g = field_70170_p.func_180495_p(hit.func_178782_a()).func_177230_c();
            }
            field_70249_b = 7;
            legacyBridgeCritical = false;
            func_70107_b(field_70165_t, field_70163_u, field_70161_v);
            return;
        }
        float speed = (float) Math.sqrt(field_70159_w * field_70159_w + field_70181_x * field_70181_x + field_70179_y * field_70179_y);
        int damage = (int) Math.ceil(speed * field_70255_ao);
        if (func_70241_g()) damage += field_70146_Z.nextInt(damage / 2 + 2);
        if (func_70027_ad()) entity.func_70015_d(5);
        var source = new legacybridge.v1122.net.minecraft.util.EntityDamageSourceIndirect("arrow", this, field_70250_c == null ? this : field_70250_c).func_76349_b();
        if (!field_70170_p.field_72995_K && entity.func_70097_a(source, damage)) {
            if (entity instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase living) {
                float flat = (float) Math.sqrt(field_70159_w * field_70159_w + field_70179_y * field_70179_y);
                if (legacyBridgeKnockback > 0 && flat > 0) living.func_70024_g(field_70159_w * legacyBridgeKnockback * 0.6 / flat, 0.1, field_70179_y * legacyBridgeKnockback * 0.6 / flat);
                func_184548_a(living);
            }
            func_70106_y();
        } else { // it bounces off
            field_70159_w *= -0.1; field_70181_x *= -0.1; field_70179_y *= -0.1;
            field_70177_z += 180; field_70257_an = 0;
        }
    }
}
