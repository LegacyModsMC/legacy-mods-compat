// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityTNTPrimed extends legacybridge.v1122.net.minecraft.entity.Entity {
    public EntityTNTPrimed(legacybridge.v1122.net.minecraft.world.World p0) {
        super(p0);
        field_70156_m = true; // preventEntitySpawning
        field_70178_ae = true; // isImmuneToFire
        func_70105_a(0.98F, 0.98F);
    }
    /** lit TNT hops up in a random direction, 80 ticks to go */
    public EntityTNTPrimed(legacybridge.v1122.net.minecraft.world.World p0, double p1, double p2, double p3, legacybridge.v1122.net.minecraft.entity.EntityLivingBase p4) {
        this(p0);
        func_70107_b(p1, p2, p3);
        float f = (float) (Math.random() * Math.PI * 2);
        field_70159_w = -Math.sin(f) * 0.02;
        field_70181_x = 0.2;
        field_70179_y = -Math.cos(f) * 0.02;
        field_70169_q = p1; field_70167_r = p2; field_70166_s = p3;
        legacyBridgePlacer = p4;
    }
    /** onUpdate: falls and slides, then explodes, as 1.12.2 */
    public void func_70071_h_() {
        field_70169_q = field_70165_t; field_70167_r = field_70163_u; field_70166_s = field_70161_v;
        if (!func_189652_ae()) field_70181_x -= 0.03999999910593033D;
        func_70091_d(legacybridge.v1122.net.minecraft.entity.MoverType.SELF, field_70159_w, field_70181_x, field_70179_y);
        field_70159_w *= 0.9800000190734863D; field_70181_x *= 0.9800000190734863D; field_70179_y *= 0.9800000190734863D;
        if (field_70122_E) { field_70159_w *= 0.699999988079071D; field_70179_y *= 0.699999988079071D; field_70181_x *= -0.5D; }
        if (--legacyBridgeFuse > 0) return;
        func_70106_y();
        if (!field_70170_p.field_72995_K) func_70515_d();
    }
    /** setFuse */
    public void func_184534_a(int p0) { legacyBridgeFuse = p0; }
    /** getFuse */
    public int func_184536_l() { return legacyBridgeFuse; }
    protected EntityTNTPrimed() {}
    private int legacyBridgeFuse = 80;
    private legacybridge.v1122.net.minecraft.entity.EntityLivingBase legacyBridgePlacer;
    /** getTntPlacedBy */
    public legacybridge.v1122.net.minecraft.entity.EntityLivingBase func_94083_c() { return legacyBridgePlacer; }
    /** explode (private in 1.12.2: a mod's own TNT has its own onUpdate) */
    private void func_70515_d() { field_70170_p.func_72876_a(this, field_70165_t, field_70163_u + field_70131_O / 16F, field_70161_v, 4F, true); }
    @Override protected void func_70014_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) { tag.func_74777_a("Fuse", (short) legacyBridgeFuse); }
    @Override protected void func_70037_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) { legacyBridgeFuse = tag.func_74765_d("Fuse"); }
}
