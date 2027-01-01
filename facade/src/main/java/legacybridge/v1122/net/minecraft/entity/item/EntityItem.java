package legacybridge.v1122.net.minecraft.entity.item;

import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.world.World;

public class EntityItem extends legacybridge.v1122.net.minecraft.entity.Entity {
    private ItemStack legacyBridgeStack = ItemStack.field_190927_a;
    /** Ticks before a player can pick it up; Tier 3 gives the modern item entity the same. */
    public int legacyBridgePickupDelay;
    public EntityItem(World world, double x, double y, double z) {
        field_70170_p = world;
        field_70165_t = x; field_70163_u = y; field_70161_v = z;
        field_70177_z = (float) (Math.random() * 360.0D);
        field_70159_w = (float) (Math.random() * 0.2D - 0.1D); field_70181_x = 0.2D; field_70179_y = (float) (Math.random() * 0.2D - 0.1D);
    }
    public EntityItem(World world, double x, double y, double z, ItemStack stack) { this(world, x, y, z); func_92058_a(stack); }
    public EntityItem(World world) { field_70170_p = world; }
    /** getItem */
    public ItemStack func_92059_d() { return legacyBridgeStack; }
    /** setDefaultPickupDelay */
    public void func_174869_p() { legacyBridgePickupDelay = 10; }
    protected EntityItem() {}
    public float field_70290_d;
    public int lifespan;
    /** 1.12.2's age in ticks. shortcut: what the mod set; the modern item counts its own */
    public int legacyBridgeAge;
    /** setItem */
    public void func_92058_a(ItemStack s) { legacyBridgeStack = s == null ? ItemStack.field_190927_a : s; }
    /** setPickupDelay */
    public void func_174867_a(int p0) { legacyBridgePickupDelay = p0; }
    /** getThrower */
    public String func_145800_j() { return legacyBridgeThrower; }
    /** setThrower */
    public void func_145799_b(String p0) { legacyBridgeThrower = p0; }
    public int func_174872_o() {
        return legacyBridgeAge; // getAge
    }
    /** cannotPickup */
    public boolean func_174874_s() { return legacyBridgePickupDelay > 0; }
    private String legacyBridgeThrower;
    /** canBeAttackedWithItem */
    @Override public boolean func_70075_an() { return false; }
    public void func_70288_d() {
        legacyBridgeAge = 4800; // setAgeToCreativeDespawnTime
    }
    public void func_174873_u() {
        legacyBridgeAge = -6000; // setNoDespawn, 1.12.2's "infinite" is -32768 plus; this is its extended lifetime
    }
}
