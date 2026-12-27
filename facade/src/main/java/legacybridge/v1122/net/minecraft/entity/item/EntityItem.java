// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityItem extends legacybridge.v1122.net.minecraft.entity.Entity {
    private legacybridge.v1122.net.minecraft.item.ItemStack legacyBridgeStack = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
    /** Ticks before a player can pick it up; Tier 3 gives the modern item entity the same. */
    public int legacyBridgePickupDelay;
    public EntityItem(legacybridge.v1122.net.minecraft.world.World world, double x, double y, double z) {
        field_70170_p = world;
        field_70165_t = x; field_70163_u = y; field_70161_v = z;
        field_70177_z = (float) (Math.random() * 360.0D);
        field_70159_w = (float) (Math.random() * 0.2D - 0.1D); field_70181_x = 0.2D; field_70179_y = (float) (Math.random() * 0.2D - 0.1D);
    }
    public EntityItem(legacybridge.v1122.net.minecraft.world.World world, double x, double y, double z, legacybridge.v1122.net.minecraft.item.ItemStack stack) { this(world, x, y, z); func_92058_a(stack); }
    public EntityItem(legacybridge.v1122.net.minecraft.world.World world) { field_70170_p = world; }
    public void func_70071_h_() {
        legacybridge.facade.Stub.hit("EntityItem.func_70071_h_()V");
    }
    protected void func_70081_e(int p0) {
        legacybridge.facade.Stub.hit("EntityItem.func_70081_e(I)V");
    }
    /** getItem */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_92059_d() { return legacyBridgeStack; }
    /** setDefaultPickupDelay */
    public void func_174869_p() { legacyBridgePickupDelay = 10; }
    protected EntityItem() {}
    // ---- added by tools/stubgen --merge
    public float field_70290_d;
    public int lifespan;
    /** 1.12.2's age in ticks. shortcut: what the mod set; the modern item counts its own */
    public int legacyBridgeAge;
    /** setItem */
    public void func_92058_a(legacybridge.v1122.net.minecraft.item.ItemStack s) { legacyBridgeStack = s == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : s; }
    /** setPickupDelay */
    public void func_174867_a(int p0) { legacyBridgePickupDelay = p0; }
    /** getThrower */
    public java.lang.String func_145800_j() { return legacyBridgeThrower; }
    /** setThrower */
    public void func_145799_b(java.lang.String p0) { legacyBridgeThrower = p0; }
    public int func_174872_o() {
        return legacyBridgeAge; // getAge
    }
    /** cannotPickup */
    public boolean func_174874_s() { return legacyBridgePickupDelay > 0; }
    private String legacyBridgeThrower;
    /** canBeAttackedWithItem */
    @Override public boolean func_70075_an() { return false; }
    // ---- added by tools/stubgen --merge
    public void func_70288_d() {
        legacyBridgeAge = 4800; // setAgeToCreativeDespawnTime
    }
    public void func_174873_u() {
        legacyBridgeAge = -6000; // setNoDespawn, 1.12.2's "infinite" is -32768 plus; this is its extended lifetime
    }
}
