// 1.12.2's fence (hand-written): joins fences, gates, walls and solid blocks; one and a half high to walk into.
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
public class BlockFence extends Block {
    public static PropertyBool field_176526_a = PropertyBool.func_177716_a("north"), field_176525_b = PropertyBool.func_177716_a("east"),
            field_176527_M = PropertyBool.func_177716_a("south"), field_176528_N = PropertyBool.func_177716_a("west");
    private static final EnumFacing[] SIDES = {EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.WEST};

    protected BlockFence() {}
    public BlockFence(legacybridge.v1122.net.minecraft.block.material.Material m, legacybridge.v1122.net.minecraft.block.material.MapColor c) {
        super(m, c);
        func_180632_j(joined(func_176223_P(), false, false, false, false));
    }
    private static IBlockState joined(IBlockState s, boolean north, boolean east, boolean south, boolean west) {
        return s.func_177226_a(field_176526_a, north).func_177226_a(field_176525_b, east).func_177226_a(field_176527_M, south).func_177226_a(field_176528_N, west);
    }
    @Override protected BlockStateContainer func_180661_e() { return new BlockStateContainer(this, new IProperty[] {field_176526_a, field_176525_b, field_176528_N, field_176527_M}); }
    @Override public IBlockState func_176203_a(int meta) { return func_176223_P(); }
    @Override public int func_176201_c(IBlockState s) { return 0; }

    private boolean joins(IBlockAccess world, BlockPos pos) {
        IBlockState s = world.func_180495_p(pos);
        Block b = s.func_177230_c();
        if (b instanceof BlockFence) return b.func_149688_o(s) == func_149688_o(func_176223_P());
        return b instanceof BlockFenceGate || b.func_149688_o(s).func_76218_k() && s.func_185917_h() && b.func_149688_o(s) != legacybridge.v1122.net.minecraft.block.material.Material.field_151572_C;
    }
    @Override public IBlockState func_176221_a(IBlockState state, IBlockAccess world, BlockPos pos) {
        return joined(state, joins(world, pos.func_177978_c()), joins(world, pos.func_177974_f()), joins(world, pos.func_177968_d()), joins(world, pos.func_177976_e()));
    }
    private static boolean on(IBlockState s, int side) { return (Boolean) s.func_177229_b(side == 0 ? field_176526_a : side == 1 ? field_176525_b : side == 2 ? field_176527_M : field_176528_N); }
    private static AxisAlignedBB arm(int side, double height) {
        return side == 0 ? new AxisAlignedBB(0.375, 0, 0, 0.625, height, 0.375) : side == 1 ? new AxisAlignedBB(0.625, 0, 0.375, 1, height, 0.625)
                : side == 2 ? new AxisAlignedBB(0.375, 0, 0.625, 0.625, height, 1) : new AxisAlignedBB(0, 0, 0.375, 0.375, height, 0.625);
    }
    @Override public void func_185477_a(IBlockState state, World world, BlockPos pos, AxisAlignedBB mask, java.util.List boxes, Entity entity, boolean actual) {
        if (!actual) state = func_176221_a(state, world, pos);
        func_185492_a(pos, mask, boxes, new AxisAlignedBB(0.375, 0, 0.375, 0.625, 1.5, 0.625));
        for (int i = 0; i < 4; i++) if (on(state, i)) func_185492_a(pos, mask, boxes, arm(i, 1.5));
    }
    @Override public AxisAlignedBB func_185496_a(IBlockState state, IBlockAccess world, BlockPos pos) {
        state = func_176221_a(state, world, pos);
        return new AxisAlignedBB(on(state, 3) ? 0 : 0.375, 0, on(state, 0) ? 0 : 0.375, on(state, 1) ? 1 : 0.625, 1, on(state, 2) ? 1 : 0.625);
    }
    @Override public boolean func_149662_c(IBlockState s) { return false; }
    @Override public boolean func_149686_d(IBlockState s) { return false; }
}
