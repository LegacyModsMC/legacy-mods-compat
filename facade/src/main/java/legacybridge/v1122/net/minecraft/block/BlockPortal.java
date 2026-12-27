package legacybridge.v1122.net.minecraft.block;

/** 1.12.2 BlockPortal, the part mods' own portals inherit (the Aether's): an X or Z axis, no collision, a thin box, translucent, drops nothing. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockPortal extends legacybridge.v1122.net.minecraft.block.BlockBreakable {
    public static final legacybridge.v1122.net.minecraft.block.properties.PropertyEnum field_176550_a = legacybridge.v1122.net.minecraft.block.properties.PropertyEnum.func_177706_a("axis", legacybridge.v1122.net.minecraft.util.EnumFacing.Axis.class, legacybridge.v1122.net.minecraft.util.EnumFacing.Axis.X, legacybridge.v1122.net.minecraft.util.EnumFacing.Axis.Z); // AXIS
    private static final legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB X_AABB = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(0.0D, 0.0D, 0.375D, 1.0D, 1.0D, 0.625D);
    private static final legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB Z_AABB = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(0.375D, 0.0D, 0.0D, 0.625D, 1.0D, 1.0D);
    private static final legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB Y_AABB = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(0.375D, 0.0D, 0.375D, 0.625D, 1.0D, 0.625D);

    protected BlockPortal() {
        super(legacybridge.v1122.net.minecraft.block.material.Material.field_151567_E, false);
        func_180632_j(field_176227_L.func_177621_b().func_177226_a(field_176550_a, legacybridge.v1122.net.minecraft.util.EnumFacing.Axis.X));
        func_149675_a(true);
    }
    @Override protected legacybridge.v1122.net.minecraft.block.state.BlockStateContainer func_180661_e() { return new legacybridge.v1122.net.minecraft.block.state.BlockStateContainer(this, new legacybridge.v1122.net.minecraft.block.properties.IProperty[] {field_176550_a}); }
    @Override public legacybridge.v1122.net.minecraft.block.state.IBlockState func_176203_a(int meta) { return func_176223_P().func_177226_a(field_176550_a, (meta & 3) == 2 ? legacybridge.v1122.net.minecraft.util.EnumFacing.Axis.Z : legacybridge.v1122.net.minecraft.util.EnumFacing.Axis.X); }
    @Override public int func_176201_c(legacybridge.v1122.net.minecraft.block.state.IBlockState state) { return state.func_177229_b(field_176550_a) == legacybridge.v1122.net.minecraft.util.EnumFacing.Axis.Z ? 2 : 1; }
    @Override public legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB func_185496_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        Object axis = state.func_177229_b(field_176550_a);
        return axis == legacybridge.v1122.net.minecraft.util.EnumFacing.Axis.X ? X_AABB : axis == legacybridge.v1122.net.minecraft.util.EnumFacing.Axis.Z ? Z_AABB : Y_AABB;
    }
    @Override public legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB func_180646_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return null; } // NULL_AABB: walk through
    @Override public boolean func_149686_d(legacybridge.v1122.net.minecraft.block.state.IBlockState state) { return false; } // isFullCube
    @Override public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState state) { return false; } // isOpaqueCube
    @Override public int func_149745_a(java.util.Random rand) { return 0; }
    @Override public legacybridge.v1122.net.minecraft.util.BlockRenderLayer func_180664_k() { return legacybridge.v1122.net.minecraft.util.BlockRenderLayer.TRANSLUCENT; }
    @Override public legacybridge.v1122.net.minecraft.block.state.BlockFaceShape func_193383_a(legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing face) { return legacybridge.v1122.net.minecraft.block.state.BlockFaceShape.UNDEFINED; }
    /** trySpawnPortal. shortcut: vanilla's nether portal isn't bridged (mods override this). */
    public boolean func_176548_d(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) { return false; }
    /** createPatternHelper. shortcut: vanilla's isn't bridged (the Aether overrides it). */
    public legacybridge.v1122.net.minecraft.block.state.pattern.BlockPattern.PatternHelper func_181089_f(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        legacybridge.facade.Stub.hit("BlockPortal.func_181089_f(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/state/pattern/BlockPattern$PatternHelper;");
        return null;
    }
}
