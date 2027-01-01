// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2's EntityHanging (Tinkers' item frames).
package legacybridge.v1122.net.minecraft.entity;

import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.util.DamageSource;

public abstract class EntityHanging extends Entity {
    private int field_70520_f;                 // tickCounter1
    protected BlockPos field_174861_a;         // hangingPosition: the block it hangs in, before the wall
    public EnumFacing field_174860_b;          // facingDirection

    protected EntityHanging() {}
    public EntityHanging(legacybridge.v1122.net.minecraft.world.World world) { super(world); func_70105_a(0.5F, 0.5F); }
    public EntityHanging(legacybridge.v1122.net.minecraft.world.World world, BlockPos pos) { this(world); field_174861_a = pos; }

    /** getWidthPixels, getHeightPixels, onBroken, playPlaceSound */
    public abstract int func_82329_d();
    public abstract int func_82330_g();
    public abstract void func_110128_b(Entity breaker);
    public abstract void func_184523_o();

    /** updateFacingWithBoundingBox */
    protected void func_174859_a(EnumFacing facing) {
        if (facing.func_176740_k().func_176720_b()) throw new IllegalArgumentException("a hanging entity can't face " + facing);
        field_174860_b = facing;
        field_70177_z = field_70126_B = facing.func_176736_b() * 90;
        func_174856_o();
    }
    /** Where the game's own one hangs, for its stand-in. */
    public void legacyBridgeHang(BlockPos at, EnumFacing facing) { field_174861_a = at; func_174859_a(facing); }
    /** updateBoundingBox: against the wall, as flat as it is */
    protected void func_174856_o() {
        if (field_174860_b == null) return;
        int w = func_82329_d(), h = func_82330_g(), dx = field_174860_b.func_82601_c(), dz = field_174860_b.func_82599_e();
        double side = w % 32 == 0 ? 0.5D : 0.0D;
        var left = field_174860_b.func_176735_f();
        double x = field_174861_a.func_177958_n() + 0.5D - dx * 0.46875D + side * left.func_82601_c(), y = field_174861_a.func_177956_o() + 0.5D + (h % 32 == 0 ? 0.5D : 0.0D), z = field_174861_a.func_177952_p() + 0.5D - dz * 0.46875D + side * left.func_82599_e();
        field_70165_t = x; field_70163_u = y; field_70161_v = z;
        double bx = (dx != 0 ? 1 : w) / 32.0D, by = h / 32.0D, bz = (dz != 0 ? 1 : w) / 32.0D;
        func_174826_a(new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(x - bx, y - by, z - bz, x + bx, y + by, z + bz));
    }
    /** setPosition */
    @Override public void func_70107_b(double x, double y, double z) {
        super.func_70107_b(x, y, z);
        field_174861_a = new BlockPos(x, y, z);
        func_174856_o();
    }
    /** onUpdate: every five seconds, is the wall still there */
    @Override public void func_70071_h_() {
        field_70169_q = field_70165_t; field_70167_r = field_70163_u; field_70166_s = field_70161_v;
        if (field_70170_p.field_72995_K || field_70520_f++ != 100) return;
        field_70520_f = 0;
        if (!field_70128_L && !func_70518_d()) { func_70106_y(); func_110128_b(null); }
    }
    /** onValidSurface: nothing in its way, a wall behind all of it, and no other hanging there */
    public boolean func_70518_d() {
        if (!field_70170_p.func_184144_a(this, func_174813_aQ()).isEmpty()) return false;
        int w = Math.max(1, func_82329_d() / 16), h = Math.max(1, func_82330_g() / 16);
        var wall = field_174861_a.func_177972_a(field_174860_b.func_176734_d());
        var left = field_174860_b.func_176735_f();
        for (int i = 0; i < w; i++) for (int j = 0; j < h; j++) {
            var at = wall.func_177967_a(left, i + (w - 1) / -2).func_177967_a(EnumFacing.UP, j + (h - 1) / -2);
            var state = field_70170_p.func_180495_p(at);
            if (!field_70170_p.isSideSolid(at, field_174860_b) && !state.func_185904_a().func_76220_a()) return false; // shortcut: 1.12.2 also took repeaters
        }
        return field_70170_p.func_175674_a(this, func_174813_aQ(), e -> e instanceof EntityHanging).isEmpty();
    }
    /** canBeCollidedWith */
    @Override public boolean func_70067_L() { return true; }
    /** hitByEntity */
    @Override public boolean func_85031_j(Entity e) {
        return e instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p && func_70097_a(DamageSource.func_76365_a(p), 0.0F);
    }
    /** getHorizontalFacing */
    @Override public EnumFacing func_174811_aO() { return field_174860_b; }
    /** attackEntityFrom: any hit takes it down */
    @Override public boolean func_70097_a(DamageSource source, float amount) {
        if (legacyBridgeVanilla) return super.func_70097_a(source, amount);
        if (func_180431_b(source)) return false;
        if (!field_70128_L && !field_70170_p.field_72995_K) { func_70106_y(); func_110128_b(source.func_76346_g()); }
        return true;
    }
    /** move, addVelocity: a push takes it down too */
    @Override public void func_70091_d(MoverType type, double x, double y, double z) { pushed(x, y, z); }
    @Override public void func_70024_g(double x, double y, double z) { pushed(x, y, z); }
    private void pushed(double x, double y, double z) {
        if (field_70170_p.field_72995_K || field_70128_L || x * x + y * y + z * z <= 0.0D) return;
        if (legacyBridgeVanilla) { func_70097_a(DamageSource.field_76377_j, 1.0F); return; }
        func_70106_y();
        func_110128_b(null);
    }
    @Override public void func_70014_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {
        tag.func_74774_a("Facing", (byte) field_174860_b.func_176736_b());
        tag.func_74768_a("TileX", field_174861_a.func_177958_n());
        tag.func_74768_a("TileY", field_174861_a.func_177956_o());
        tag.func_74768_a("TileZ", field_174861_a.func_177952_p());
    }
    @Override public void func_70037_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {
        field_174861_a = new BlockPos(tag.func_74762_e("TileX"), tag.func_74762_e("TileY"), tag.func_74762_e("TileZ"));
        func_174859_a(EnumFacing.func_176731_b(tag.func_74771_c("Facing")));
    }
    /** entityDropItem: a little away from the wall */
    @Override public legacybridge.v1122.net.minecraft.entity.item.EntityItem func_70099_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, float offsetY) {
        var item = new legacybridge.v1122.net.minecraft.entity.item.EntityItem(field_70170_p, field_70165_t + field_174860_b.func_82601_c() * 0.15F, field_70163_u + offsetY, field_70161_v + field_174860_b.func_82599_e() * 0.15F, stack);
        item.func_174869_p();
        field_70170_p.func_72838_d(item);
        return item;
    }
    /** getHangingPosition */
    public BlockPos func_174857_n() { return field_174861_a; }
}
