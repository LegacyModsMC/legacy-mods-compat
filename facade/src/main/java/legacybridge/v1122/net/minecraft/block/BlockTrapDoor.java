// 1.12.2's trapdoor (hand-written): hangs on the side it was placed against, opens by hand (not iron) or redstone.
package legacybridge.v1122.net.minecraft.block;

import legacybridge.v1122.net.minecraft.block.material.Material;
import legacybridge.v1122.net.minecraft.block.properties.IProperty;
import legacybridge.v1122.net.minecraft.block.properties.PropertyBool;
import legacybridge.v1122.net.minecraft.block.properties.PropertyDirection;
import legacybridge.v1122.net.minecraft.block.properties.PropertyEnum;
import legacybridge.v1122.net.minecraft.block.state.BlockFaceShape;
import legacybridge.v1122.net.minecraft.block.state.BlockStateContainer;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.EnumHand;
import legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.IBlockAccess;
import legacybridge.v1122.net.minecraft.world.World;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockTrapDoor extends Block {
    public static PropertyDirection field_176284_a = BlockHorizontal.field_185512_D;
    public static PropertyBool field_176283_b = PropertyBool.func_177716_a("open");
    public static PropertyEnum field_176285_M = PropertyEnum.func_177709_a("half", BlockTrapDoor.DoorHalf.class);
    private static final EnumFacing[] BY_META = {EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.WEST, EnumFacing.EAST};

    protected BlockTrapDoor() {}
    public BlockTrapDoor(Material material) {
        super(material);
        func_180632_j(func_176223_P().func_177226_a(field_176284_a, EnumFacing.NORTH).func_177226_a(field_176283_b, false).func_177226_a(field_176285_M, DoorHalf.BOTTOM));
        func_149647_a(legacybridge.v1122.net.minecraft.creativetab.CreativeTabs.field_78028_d);
    }
    @Override protected BlockStateContainer func_180661_e() { return new BlockStateContainer(this, new IProperty[] {field_176284_a, field_176283_b, field_176285_M}); }

    protected static EnumFacing func_176281_b(int meta) { return BY_META[meta & 3]; }
    protected static int func_176282_a(EnumFacing facing) { return Math.max(0, java.util.Arrays.asList(BY_META).indexOf(facing)); }
    @Override public IBlockState func_176203_a(int meta) {
        return func_176223_P().func_177226_a(field_176284_a, func_176281_b(meta)).func_177226_a(field_176283_b, (meta & 4) != 0).func_177226_a(field_176285_M, (meta & 8) != 0 ? DoorHalf.TOP : DoorHalf.BOTTOM);
    }
    @Override public int func_176201_c(IBlockState s) { return func_176282_a((EnumFacing) s.func_177229_b(field_176284_a)) | (open(s) ? 4 : 0) | (top(s) ? 8 : 0); }
    private static boolean open(IBlockState s) { return (Boolean) s.func_177229_b(field_176283_b); }
    private static boolean top(IBlockState s) { return s.func_177229_b(field_176285_M) == DoorHalf.TOP; }

    @Override public AxisAlignedBB func_185496_a(IBlockState s, IBlockAccess world, BlockPos pos) {
        double t = 0.1875; // three pixels thick
        if (!open(s)) return top(s) ? new AxisAlignedBB(0, 1 - t, 0, 1, 1, 1) : new AxisAlignedBB(0, 0, 0, 1, t, 1);
        return switch ((EnumFacing) s.func_177229_b(field_176284_a)) {
            case SOUTH -> new AxisAlignedBB(0, 0, 0, 1, 1, t);
            case WEST -> new AxisAlignedBB(1 - t, 0, 0, 1, 1, 1);
            case EAST -> new AxisAlignedBB(0, 0, 0, t, 1, 1);
            default -> new AxisAlignedBB(0, 0, 1 - t, 1, 1, 1);
        };
    }
    @Override public boolean func_149662_c(IBlockState s) { return false; }
    @Override public boolean func_149686_d(IBlockState s) { return false; }
    /** isPassable */
    @Override public boolean func_176205_b(IBlockAccess world, BlockPos pos) { return !open(world.func_180495_p(pos)); }
    @Override public legacybridge.v1122.net.minecraft.util.BlockRenderLayer func_180664_k() { return legacybridge.v1122.net.minecraft.util.BlockRenderLayer.CUTOUT; }
    @Override public BlockFaceShape func_193383_a(IBlockAccess world, IBlockState s, BlockPos pos, EnumFacing side) {
        return !open(s) && side == (top(s) ? EnumFacing.UP : EnumFacing.DOWN) ? BlockFaceShape.SOLID : BlockFaceShape.UNDEFINED;
    }

    @Override public boolean func_180639_a(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing side, float x, float y, float z) {
        if (field_149764_J == Material.field_151573_f) return false;
        state = state.func_177226_a(field_176283_b, !open(state));
        world.func_180501_a(pos, state, 2);
        func_185731_a(player, world, pos, open(state));
        return true;
    }
    /** playSound */
    protected void func_185731_a(EntityPlayer player, World world, BlockPos pos, boolean opened) {
        boolean iron = field_149764_J == Material.field_151573_f;
        world.func_180498_a(player, opened ? (iron ? 1037 : 1007) : (iron ? 1036 : 1013), pos, 0);
    }
    @Override public void func_189540_a(IBlockState state, World world, BlockPos pos, Block changed, BlockPos from) {
        if (world.field_72995_K) return;
        boolean powered = world.func_175640_z(pos);
        if (!powered && !changed.func_176223_P().func_185897_m() || powered == open(state)) return; // only redstone closes one opened by hand
        world.func_180501_a(pos, state.func_177226_a(field_176283_b, powered), 2);
        func_185731_a(null, world, pos, powered);
    }
    @Override public boolean func_176198_a(World world, BlockPos pos, EnumFacing side) { return true; }
    @Override public IBlockState func_180642_a(World world, BlockPos pos, EnumFacing side, float hx, float hy, float hz, int meta, EntityLivingBase placer) {
        boolean wall = side.func_176740_k().func_176722_c();
        return func_176223_P().func_177226_a(field_176284_a, wall ? side : placer.func_174811_aO().func_176734_d())
                .func_177226_a(field_176285_M, (wall ? hy > 0.5F : side == EnumFacing.DOWN) ? DoorHalf.TOP : DoorHalf.BOTTOM)
                .func_177226_a(field_176283_b, world.func_175640_z(pos));
    }
    @Override public IBlockState func_185499_a(IBlockState s, legacybridge.v1122.net.minecraft.util.Rotation turn) { return s.func_177226_a(field_176284_a, turn.func_185831_a((EnumFacing) s.func_177229_b(field_176284_a))); }
    @Override public IBlockState func_185471_a(IBlockState s, legacybridge.v1122.net.minecraft.util.Mirror mirror) { return s.func_185907_a(mirror.func_185800_a((EnumFacing) s.func_177229_b(field_176284_a))); }
    /** Forge: an open one over a ladder on the same side carries the climb on */
    @Override public boolean isLadder(IBlockState s, IBlockAccess world, BlockPos pos, EntityLivingBase entity) {
        if (!open(s)) return false;
        IBlockState below = world.func_180495_p(pos.func_177977_b());
        return below.func_177230_c() instanceof BlockLadder && below.func_177229_b(BlockHorizontal.field_185512_D) == s.func_177229_b(field_176284_a);
    }

    public enum DoorHalf implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        TOP, BOTTOM;
        public String func_176610_l() { return name().toLowerCase(java.util.Locale.ROOT); }
        @Override public String toString() { return func_176610_l(); }
    }
}
