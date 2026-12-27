// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class EntityFlying extends legacybridge.v1122.net.minecraft.entity.EntityLiving {
    protected EntityFlying() {}
    public EntityFlying(legacybridge.v1122.net.minecraft.world.World world) { super(world); }
    /** travel: no gravity, the same drag in every direction, as 1.12.2 */
    public void func_191986_a(float p0, float p1, float p2) {
        boolean water = func_70090_H(), fluid = water || func_180799_ab();
        float friction = fluid ? 0 : legacyBridgeFriction();
        func_191958_b(p0, p1, p2, !fluid && field_70122_E ? 0.1F * 0.16277136F / (friction * friction * friction) : 0.02F);
        func_70091_d(MoverType.SELF, field_70159_w, field_70181_x, field_70179_y);
        float slow = water ? 0.8F : fluid ? 0.5F : legacyBridgeFriction();
        field_70159_w *= slow; field_70181_x *= slow; field_70179_y *= slow;
    }
    /** fall and updateFallState: nothing, it flies */
    @Override public void func_180430_e(float distance, float multiplier) {}
    @Override protected void func_184231_a(double y, boolean onGround, legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {}
}
