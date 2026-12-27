// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockTorch extends legacybridge.v1122.net.minecraft.block.Block {
    public static final legacybridge.v1122.net.minecraft.block.properties.PropertyDirection field_176596_a = legacybridge.v1122.net.minecraft.block.properties.PropertyDirection.func_177712_a("facing", f -> f != legacybridge.v1122.net.minecraft.util.EnumFacing.DOWN);
    // Hand-implemented to 1.12.2 semantics: the facing is the torch's direction away from its wall (UP = standing); metadata 1 east, 2 west, 3 south, 4 north, 5 up.
    // shortcut: a torch attaches to full cubes only (1.12.2 also took fences and the like on top); add face shapes when a mod's torch needs them.
    private static final legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB STANDING = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(0.4, 0, 0.4, 0.6, 0.6, 0.6),
            EAST = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(0, 0.2, 0.35, 0.3, 0.8, 0.65), WEST = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(0.7, 0.2, 0.35, 1, 0.8, 0.65),
            SOUTH = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(0.35, 0.2, 0, 0.65, 0.8, 0.3), NORTH = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(0.35, 0.2, 0.7, 0.65, 0.8, 1);

    protected BlockTorch() {
        super(legacybridge.v1122.net.minecraft.block.material.Material.field_151594_q);
        func_180632_j(func_176223_P().func_177226_a(field_176596_a, legacybridge.v1122.net.minecraft.util.EnumFacing.UP));
        func_149675_a(true);
    }

    @Override protected legacybridge.v1122.net.minecraft.block.state.BlockStateContainer func_180661_e() { return new legacybridge.v1122.net.minecraft.block.state.BlockStateContainer(this, new legacybridge.v1122.net.minecraft.block.properties.IProperty[]{field_176596_a}); }

    @Override public legacybridge.v1122.net.minecraft.block.state.IBlockState func_176203_a(int meta) {
        var f = switch (meta) { case 1 -> legacybridge.v1122.net.minecraft.util.EnumFacing.EAST; case 2 -> legacybridge.v1122.net.minecraft.util.EnumFacing.WEST; case 3 -> legacybridge.v1122.net.minecraft.util.EnumFacing.SOUTH; case 4 -> legacybridge.v1122.net.minecraft.util.EnumFacing.NORTH; default -> legacybridge.v1122.net.minecraft.util.EnumFacing.UP; };
        return func_176223_P().func_177226_a(field_176596_a, f);
    }

    @Override public int func_176201_c(legacybridge.v1122.net.minecraft.block.state.IBlockState state) {
        return switch ((legacybridge.v1122.net.minecraft.util.EnumFacing) state.func_177229_b(field_176596_a)) { case EAST -> 1; case WEST -> 2; case SOUTH -> 3; case NORTH -> 4; default -> 5; };
    }

    @Override public legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB func_185496_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        return switch ((legacybridge.v1122.net.minecraft.util.EnumFacing) state.func_177229_b(field_176596_a)) { case EAST -> EAST; case WEST -> WEST; case SOUTH -> SOUTH; case NORTH -> NORTH; default -> STANDING; };
    }

    @Override public legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB func_180646_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return field_185506_k; }
    @Override public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState state) { return false; }
    @Override public boolean func_149686_d(legacybridge.v1122.net.minecraft.block.state.IBlockState state) { return false; }

    private boolean attachesTo(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing facing) {
        if (facing == legacybridge.v1122.net.minecraft.util.EnumFacing.DOWN) return false;
        return world.func_180495_p(pos.func_177967_a(facing.func_176734_d(), 1)).func_185917_h();
    }

    @Override public boolean func_176196_c(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        for (var f : legacybridge.v1122.net.minecraft.util.EnumFacing.values()) if (attachesTo(world, pos, f)) return true;
        return false;
    }

    @Override public legacybridge.v1122.net.minecraft.block.state.IBlockState func_180642_a(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing facing, float hx, float hy, float hz, int meta, legacybridge.v1122.net.minecraft.entity.EntityLivingBase placer) {
        if (attachesTo(world, pos, facing)) return func_176223_P().func_177226_a(field_176596_a, facing);
        for (var f : legacybridge.v1122.net.minecraft.util.EnumFacing.Plane.HORIZONTAL.func_179516_a()) if (attachesTo(world, pos, f)) return func_176223_P().func_177226_a(field_176596_a, f);
        return func_176223_P();
    }

    /** neighborChanged: a torch whose wall or floor went drops as an item. */
    @Override public void func_189540_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.block.Block block, legacybridge.v1122.net.minecraft.util.math.BlockPos from) {
        if (attachesTo(world, pos, (legacybridge.v1122.net.minecraft.util.EnumFacing) state.func_177229_b(field_176596_a))) return;
        func_176226_b(world, pos, state, 0);
        world.func_175698_g(pos);
    }
}
