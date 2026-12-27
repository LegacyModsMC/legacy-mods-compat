// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

import legacybridge.v1122.net.minecraft.block.properties.IProperty;
import legacybridge.v1122.net.minecraft.block.properties.PropertyBool;
import legacybridge.v1122.net.minecraft.block.properties.PropertyEnum;
import legacybridge.v1122.net.minecraft.block.state.BlockStateContainer;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.entity.Entity;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.EnumHand;
import legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.IBlockAccess;
import legacybridge.v1122.net.minecraft.world.World;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockStairs extends legacybridge.v1122.net.minecraft.block.Block {
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyDirection field_176309_a = legacybridge.v1122.net.minecraft.block.BlockHorizontal.field_185512_D; // vanilla 1.12.2
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyEnum field_176308_b = legacybridge.v1122.net.minecraft.block.properties.PropertyEnum.func_177709_a("half", BlockStairs.EnumHalf.class); // vanilla 1.12.2
    public static final PropertyEnum field_176310_M = PropertyEnum.func_177709_a("shape", BlockStairs.EnumShape.class); // SHAPE: its real name, so today's stairs share it (VanillaContent)
    protected BlockStairs() {}

    public enum EnumShape implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        STRAIGHT, INNER_LEFT, INNER_RIGHT, OUTER_LEFT, OUTER_RIGHT;
        public String func_176610_l() { return name().toLowerCase(java.util.Locale.ROOT); }
        @Override public String toString() { return func_176610_l(); }
    }

    @Override protected BlockStateContainer func_180661_e() { return new BlockStateContainer(this, new IProperty[] {field_176309_a, field_176308_b, field_176310_M}); }
    @Override public IBlockState func_176203_a(int meta) {
        return func_176223_P().func_177226_a(field_176308_b, (meta & 4) > 0 ? EnumHalf.TOP : EnumHalf.BOTTOM)
                .func_177226_a(field_176309_a, EnumFacing.func_82600_a(5 - (meta & 3))).func_177226_a(field_176310_M, EnumShape.STRAIGHT);
    }
    @Override public int func_176201_c(IBlockState s) {
        return (s.func_177229_b(field_176308_b) == EnumHalf.TOP ? 4 : 0) | (5 - ((EnumFacing) s.func_177229_b(field_176309_a)).func_176745_a());
    }
    @Override public IBlockState func_180642_a(World world, BlockPos pos, EnumFacing side, float hx, float hy, float hz, int meta, EntityLivingBase placer) {
        return func_176223_P().func_177226_a(field_176309_a, placer.func_174811_aO()).func_177226_a(field_176310_M, EnumShape.STRAIGHT)
                .func_177226_a(field_176308_b, side != EnumFacing.DOWN && (side == EnumFacing.UP || hy <= 0.5F) ? EnumHalf.BOTTOM : EnumHalf.TOP);
    }
    @Override public IBlockState func_176221_a(IBlockState state, IBlockAccess world, BlockPos pos) { return state.func_177226_a(field_176310_M, shape(state, world, pos)); }

    private static EnumShape shape(IBlockState state, IBlockAccess world, BlockPos pos) {
        EnumFacing facing = (EnumFacing) state.func_177229_b(field_176309_a);
        IBlockState ahead = world.func_180495_p(pos.func_177972_a(facing));
        if (sameHalf(ahead, state)) {
            EnumFacing f = (EnumFacing) ahead.func_177229_b(field_176309_a);
            if (f.func_176740_k() != facing.func_176740_k() && different(state, world, pos.func_177972_a(f.func_176734_d())))
                return f == facing.func_176735_f() ? EnumShape.OUTER_LEFT : EnumShape.OUTER_RIGHT;
        }
        IBlockState behind = world.func_180495_p(pos.func_177972_a(facing.func_176734_d()));
        if (sameHalf(behind, state)) {
            EnumFacing f = (EnumFacing) behind.func_177229_b(field_176309_a);
            if (f.func_176740_k() != facing.func_176740_k() && different(state, world, pos.func_177972_a(f)))
                return f == facing.func_176735_f() ? EnumShape.INNER_LEFT : EnumShape.INNER_RIGHT;
        }
        return EnumShape.STRAIGHT;
    }
    private static boolean sameHalf(IBlockState other, IBlockState state) { return other.func_177230_c() instanceof BlockStairs && other.func_177229_b(field_176308_b) == state.func_177229_b(field_176308_b); }
    private static boolean different(IBlockState state, IBlockAccess world, BlockPos pos) {
        IBlockState s = world.func_180495_p(pos);
        return !sameHalf(s, state) || s.func_177229_b(field_176309_a) != state.func_177229_b(field_176309_a);
    }

    /** The slab half, plus the step: half a block when straight or inner, a quarter more when inner, only a quarter when outer. */
    @Override public void func_185477_a(IBlockState state, World world, BlockPos pos, AxisAlignedBB mask, java.util.List boxes, Entity entity, boolean actual) {
        if (!actual) state = func_176221_a(state, world, pos);
        boolean top = state.func_177229_b(field_176308_b) == EnumHalf.TOP;
        EnumFacing facing = (EnumFacing) state.func_177229_b(field_176309_a);
        EnumShape shape = (EnumShape) state.func_177229_b(field_176310_M);
        double low = top ? 0 : 0.5, high = top ? 0.5 : 1;
        func_185492_a(pos, mask, boxes, top ? new AxisAlignedBB(0, 0.5, 0, 1, 1, 1) : new AxisAlignedBB(0, 0, 0, 1, 0.5, 1));
        if (shape == EnumShape.STRAIGHT || shape == EnumShape.INNER_LEFT || shape == EnumShape.INNER_RIGHT)
            func_185492_a(pos, mask, boxes, new AxisAlignedBB(facing == EnumFacing.EAST ? 0.5 : 0, low, facing == EnumFacing.SOUTH ? 0.5 : 0,
                    facing == EnumFacing.WEST ? 0.5 : 1, high, facing == EnumFacing.NORTH ? 0.5 : 1));
        if (shape != EnumShape.STRAIGHT) {
            EnumFacing corner = shape == EnumShape.OUTER_RIGHT ? facing.func_176746_e() : shape == EnumShape.INNER_RIGHT ? facing.func_176734_d()
                    : shape == EnumShape.INNER_LEFT ? facing.func_176735_f() : facing;
            double x = corner == EnumFacing.SOUTH || corner == EnumFacing.EAST ? 0.5 : 0, z = corner == EnumFacing.SOUTH || corner == EnumFacing.WEST ? 0.5 : 0;
            func_185492_a(pos, mask, boxes, new AxisAlignedBB(x, low, z, x + 0.5, high, z + 0.5));
        }
    }
    @Override public boolean func_149662_c(IBlockState s) { return false; }
    @Override public boolean func_149686_d(IBlockState s) { return false; }
    @Override public boolean func_185481_k(IBlockState s) { return s.func_177229_b(field_176308_b) == EnumHalf.TOP; }
    public enum EnumHalf implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        TOP, BOTTOM;
        public String func_176610_l() { return name().toLowerCase(java.util.Locale.ROOT); }
        @Override public String toString() { return func_176610_l(); }
    }
    // ---- added by tools/stubgen --merge
    protected BlockStairs(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) {
        // 1.12.2: takes material, hardness, resistance and sound from the model block
        super(p0.func_177230_c().field_149764_J);
        Block model = p0.func_177230_c();
        func_149711_c(model.field_149782_v);
        field_149781_w = model.field_149781_w;
        func_149672_a(model.field_149762_H);
        func_149713_g(255);
    }
}
