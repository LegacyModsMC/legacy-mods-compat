package legacybridge.v1122.net.minecraft.entity;

import legacybridge.v1122.net.minecraft.util.math.BlockPos;

public abstract class EntityCreature extends EntityLiving {
    protected EntityCreature() {}
    public EntityCreature(legacybridge.v1122.net.minecraft.world.World world) { super(world); }
    private BlockPos legacyBridgeHome = BlockPos.field_177992_a;
    private float legacyBridgeHomeRadius = -1.0F;
    /** isWithinHomeDistanceFromPosition */
    public boolean func_180485_d(BlockPos p) { return legacyBridgeHomeRadius == -1.0F || legacyBridgeHome.func_177951_i(p) < (double) (legacyBridgeHomeRadius * legacyBridgeHomeRadius); }
    /** setHomePosAndDistance */
    public void func_175449_a(BlockPos p, int radius) { legacyBridgeHome = p; legacyBridgeHomeRadius = (float) radius; }
    /** getHomePosition */
    public BlockPos func_180486_cf() { return legacyBridgeHome; }
    /** getMaximumHomeDistance */
    public float func_110174_bM() { return legacyBridgeHomeRadius; }
    /** detachHome */
    public void func_110177_bN() { legacyBridgeHomeRadius = -1.0F; }
    /** hasHome */
    public boolean func_110175_bO() { return legacyBridgeHomeRadius != -1.0F; }
    /** getCanSpawnHere: and it likes the spot */
    @Override public boolean func_70601_bi() { return super.func_70601_bi() && func_180484_a(legacyBridgeFeet()) >= 0F; }
    /** The block its feet are in */
    protected BlockPos legacyBridgeFeet() { return new BlockPos(field_70165_t, func_174813_aQ().field_72338_b, field_70161_v); }
    /** getBlockPathWeight: how much it likes to be there */
    public float func_180484_a(BlockPos p0) {
        return 0F;
    }
    public boolean func_70781_l() {
        return field_70699_by != null && !field_70699_by.func_75500_f(); // hasPath
    }
}
