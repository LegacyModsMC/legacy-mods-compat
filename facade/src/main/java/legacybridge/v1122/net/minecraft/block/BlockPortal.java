package legacybridge.v1122.net.minecraft.block;

import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.IBlockAccess;

/** 1.12.2 BlockPortal, the part mods' own portals inherit (the Aether's): an X or Z axis, no collision, a thin box, translucent, drops nothing. */
public class BlockPortal extends BlockBreakable {
    public static final legacybridge.v1122.net.minecraft.block.properties.PropertyEnum field_176550_a = legacybridge.v1122.net.minecraft.block.properties.PropertyEnum.func_177706_a("axis", EnumFacing.Axis.class, EnumFacing.Axis.X, EnumFacing.Axis.Z); // AXIS
    private static final AxisAlignedBB X_AABB = new AxisAlignedBB(0.0D, 0.0D, 0.375D, 1.0D, 1.0D, 0.625D);
    private static final AxisAlignedBB Z_AABB = new AxisAlignedBB(0.375D, 0.0D, 0.0D, 0.625D, 1.0D, 1.0D);
    private static final AxisAlignedBB Y_AABB = new AxisAlignedBB(0.375D, 0.0D, 0.375D, 0.625D, 1.0D, 0.625D);

    public BlockPortal() {
        super(legacybridge.v1122.net.minecraft.block.material.Material.field_151567_E, false);
        func_180632_j(field_176227_L.func_177621_b().func_177226_a(field_176550_a, EnumFacing.Axis.X));
        func_149675_a(true);
    }
    @Override protected legacybridge.v1122.net.minecraft.block.state.BlockStateContainer func_180661_e() { return new legacybridge.v1122.net.minecraft.block.state.BlockStateContainer(this, new legacybridge.v1122.net.minecraft.block.properties.IProperty[] {field_176550_a}); }
    @Override public IBlockState func_176203_a(int meta) { return func_176223_P().func_177226_a(field_176550_a, (meta & 3) == 2 ? EnumFacing.Axis.Z : EnumFacing.Axis.X); }
    @Override public int func_176201_c(IBlockState state) { return state.func_177229_b(field_176550_a) == EnumFacing.Axis.Z ? 2 : 1; }
    @Override public AxisAlignedBB func_185496_a(IBlockState state, IBlockAccess world, BlockPos pos) {
        Object axis = state.func_177229_b(field_176550_a);
        return axis == EnumFacing.Axis.X ? X_AABB : axis == EnumFacing.Axis.Z ? Z_AABB : Y_AABB;
    }
    @Override public AxisAlignedBB func_180646_a(IBlockState state, IBlockAccess world, BlockPos pos) { return null; } // NULL_AABB: walk through
    @Override public boolean func_149686_d(IBlockState state) { return false; } // isFullCube
    @Override public boolean func_149662_c(IBlockState state) { return false; } // isOpaqueCube
    @Override public int func_149745_a(java.util.Random rand) { return 0; }
    @Override public legacybridge.v1122.net.minecraft.util.BlockRenderLayer func_180664_k() { return legacybridge.v1122.net.minecraft.util.BlockRenderLayer.TRANSLUCENT; }
    @Override public legacybridge.v1122.net.minecraft.block.state.BlockFaceShape func_193383_a(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) { return legacybridge.v1122.net.minecraft.block.state.BlockFaceShape.UNDEFINED; }
    /** trySpawnPortal. shortcut: vanilla's nether portal isn't bridged (mods override this). */
    public boolean func_176548_d(legacybridge.v1122.net.minecraft.world.World p0, BlockPos p1) { return false; }
}
