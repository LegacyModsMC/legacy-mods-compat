// 1.12.2's fence gate (hand-written): opens by hand or redstone, away from whoever opens it.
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

public class BlockFenceGate extends BlockHorizontal {
    public static PropertyBool field_176466_a = PropertyBool.func_177716_a("open");
    public static PropertyBool field_176465_b = PropertyBool.func_177716_a("powered");
    public static PropertyBool field_176467_M = PropertyBool.func_177716_a("in_wall");

    protected BlockFenceGate() {}
    public BlockFenceGate(BlockPlanks.EnumType wood) {
        super(legacybridge.v1122.net.minecraft.block.material.Material.field_151575_d);
        func_180632_j(func_176223_P().func_177226_a(field_185512_D, EnumFacing.NORTH).func_177226_a(field_176466_a, false).func_177226_a(field_176465_b, false).func_177226_a(field_176467_M, false));
    }
    @Override protected BlockStateContainer func_180661_e() { return new BlockStateContainer(this, new IProperty[] {field_185512_D, field_176466_a, field_176465_b, field_176467_M}); }
    @Override public IBlockState func_176203_a(int meta) {
        return func_176223_P().func_177226_a(field_185512_D, EnumFacing.func_176731_b(meta & 3)).func_177226_a(field_176466_a, (meta & 4) != 0).func_177226_a(field_176465_b, (meta & 8) != 0);
    }
    @Override public int func_176201_c(IBlockState s) {
        return ((EnumFacing) s.func_177229_b(field_185512_D)).func_176736_b() | ((Boolean) s.func_177229_b(field_176466_a) ? 4 : 0) | ((Boolean) s.func_177229_b(field_176465_b) ? 8 : 0);
    }
    @Override public IBlockState func_180642_a(World world, BlockPos pos, EnumFacing side, float hx, float hy, float hz, int meta, EntityLivingBase placer) {
        boolean powered = world.func_175640_z(pos);
        return func_176223_P().func_177226_a(field_185512_D, placer.func_174811_aO()).func_177226_a(field_176466_a, powered).func_177226_a(field_176465_b, powered);
    }
    public boolean func_180639_a(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing side, float x, float y, float z) {
        if ((Boolean) state.func_177229_b(field_176466_a)) state = state.func_177226_a(field_176466_a, false);
        else {
            EnumFacing way = player.func_174811_aO();
            if (state.func_177229_b(field_185512_D) == way.func_176734_d()) state = state.func_177226_a(field_185512_D, way);
            state = state.func_177226_a(field_176466_a, true);
        }
        world.func_180501_a(pos, state, 10);
        world.func_180498_a(player, (Boolean) state.func_177229_b(field_176466_a) ? 1008 : 1014, pos, 0);
        return true;
    }
    @Override public void func_189540_a(IBlockState state, World world, BlockPos pos, Block changed, BlockPos from) {
        if (world.field_72995_K) return;
        boolean powered = world.func_175640_z(pos);
        if (powered != (Boolean) state.func_177229_b(field_176465_b)) world.func_180501_a(pos, state.func_177226_a(field_176465_b, powered).func_177226_a(field_176466_a, powered), 2);
    }
    /** isPassable */
    @Override public boolean func_176205_b(IBlockAccess world, BlockPos pos) { return (Boolean) world.func_180495_p(pos).func_177229_b(field_176466_a); }
    private static boolean alongX(IBlockState s) { return ((EnumFacing) s.func_177229_b(field_185512_D)).func_176740_k() == EnumFacing.Axis.Z; }
    @Override public AxisAlignedBB func_185496_a(IBlockState s, IBlockAccess world, BlockPos pos) {
        return alongX(s) ? new AxisAlignedBB(0, 0, 0.375, 1, 1, 0.625) : new AxisAlignedBB(0.375, 0, 0, 0.625, 1, 1);
    }
    @Override public void func_185477_a(IBlockState s, World world, BlockPos pos, AxisAlignedBB mask, java.util.List boxes, Entity entity, boolean actual) {
        if (!(Boolean) s.func_177229_b(field_176466_a)) func_185492_a(pos, mask, boxes, alongX(s) ? new AxisAlignedBB(0, 0, 0.375, 1, 1.5, 0.625) : new AxisAlignedBB(0.375, 0, 0, 0.625, 1.5, 1));
    }
    @Override public boolean func_149662_c(IBlockState s) { return false; }
    @Override public boolean func_149686_d(IBlockState s) { return false; }
}
