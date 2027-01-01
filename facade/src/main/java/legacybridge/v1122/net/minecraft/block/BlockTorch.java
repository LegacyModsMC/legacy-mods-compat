package legacybridge.v1122.net.minecraft.block;

import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;

public class BlockTorch extends Block {
    public static final legacybridge.v1122.net.minecraft.block.properties.PropertyDirection field_176596_a = legacybridge.v1122.net.minecraft.block.properties.PropertyDirection.func_177712_a("facing", f -> f != EnumFacing.DOWN);
    // Hand-implemented to 1.12.2 semantics: the facing is the torch's direction away from its wall (UP = standing); metadata 1 east, 2 west, 3 south, 4 north, 5 up.
    // shortcut: a torch attaches to full cubes only (1.12.2 also took fences and the like on top); add face shapes when a mod's torch needs them.
    private static final AxisAlignedBB STANDING = new AxisAlignedBB(0.4, 0, 0.4, 0.6, 0.6, 0.6),
            EAST = new AxisAlignedBB(0, 0.2, 0.35, 0.3, 0.8, 0.65), WEST = new AxisAlignedBB(0.7, 0.2, 0.35, 1, 0.8, 0.65),
            SOUTH = new AxisAlignedBB(0.35, 0.2, 0, 0.65, 0.8, 0.3), NORTH = new AxisAlignedBB(0.35, 0.2, 0.7, 0.65, 0.8, 1);

    protected BlockTorch() {
        super(legacybridge.v1122.net.minecraft.block.material.Material.field_151594_q);
        func_180632_j(func_176223_P().func_177226_a(field_176596_a, EnumFacing.UP));
        func_149675_a(true);
    }

    @Override protected legacybridge.v1122.net.minecraft.block.state.BlockStateContainer func_180661_e() { return new legacybridge.v1122.net.minecraft.block.state.BlockStateContainer(this, new legacybridge.v1122.net.minecraft.block.properties.IProperty[]{field_176596_a}); }

    @Override public IBlockState func_176203_a(int meta) {
        var f = switch (meta) { case 1 -> EnumFacing.EAST; case 2 -> EnumFacing.WEST; case 3 -> EnumFacing.SOUTH; case 4 -> EnumFacing.NORTH; default -> EnumFacing.UP; };
        return func_176223_P().func_177226_a(field_176596_a, f);
    }

    @Override public int func_176201_c(IBlockState state) {
        return switch ((EnumFacing) state.func_177229_b(field_176596_a)) { case EAST -> 1; case WEST -> 2; case SOUTH -> 3; case NORTH -> 4; default -> 5; };
    }

    @Override public AxisAlignedBB func_185496_a(IBlockState state, legacybridge.v1122.net.minecraft.world.IBlockAccess world, BlockPos pos) {
        return switch ((EnumFacing) state.func_177229_b(field_176596_a)) { case EAST -> EAST; case WEST -> WEST; case SOUTH -> SOUTH; case NORTH -> NORTH; default -> STANDING; };
    }

    @Override public AxisAlignedBB func_180646_a(IBlockState state, legacybridge.v1122.net.minecraft.world.IBlockAccess world, BlockPos pos) { return field_185506_k; }
    @Override public boolean func_149662_c(IBlockState state) { return false; }
    @Override public boolean func_149686_d(IBlockState state) { return false; }

    private boolean attachesTo(World world, BlockPos pos, EnumFacing facing) {
        if (facing == EnumFacing.DOWN) return false;
        return world.func_180495_p(pos.func_177967_a(facing.func_176734_d(), 1)).func_185917_h();
    }

    @Override public boolean func_176196_c(World world, BlockPos pos) {
        for (var f : EnumFacing.values()) if (attachesTo(world, pos, f)) return true;
        return false;
    }

    @Override public IBlockState func_180642_a(World world, BlockPos pos, EnumFacing facing, float hx, float hy, float hz, int meta, legacybridge.v1122.net.minecraft.entity.EntityLivingBase placer) {
        if (attachesTo(world, pos, facing)) return func_176223_P().func_177226_a(field_176596_a, facing);
        for (var f : EnumFacing.Plane.HORIZONTAL.func_179516_a()) if (attachesTo(world, pos, f)) return func_176223_P().func_177226_a(field_176596_a, f);
        return func_176223_P();
    }

    /** neighborChanged: a torch whose wall or floor went drops as an item. */
    @Override public void func_189540_a(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
        if (attachesTo(world, pos, (EnumFacing) state.func_177229_b(field_176596_a))) return;
        func_176226_b(world, pos, state, 0);
        world.func_175698_g(pos);
    }
}
