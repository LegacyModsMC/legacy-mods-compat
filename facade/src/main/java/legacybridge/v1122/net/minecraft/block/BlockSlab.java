// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
// shortcut: not abstract (1.12.2 is) so VanillaContent can build vanilla slabs/rails from it; give it real subclasses if a mod needs isDouble()/rail shapes.
public class BlockSlab extends legacybridge.v1122.net.minecraft.block.Block {
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyEnum field_176554_a = legacybridge.v1122.net.minecraft.block.properties.PropertyEnum.func_177709_a("half", BlockSlab.EnumBlockHalf.class); // vanilla 1.12.2
    public BlockSlab(legacybridge.v1122.net.minecraft.block.material.Material p0) {
        super(p0);
        func_149713_g(255);
    }
    private static final legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB
            BOTTOM_HALF = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(0, 0, 0, 1, 0.5, 1),
            TOP_HALF = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(0, 0.5, 0, 1, 1, 1);
    private boolean top(legacybridge.v1122.net.minecraft.block.state.IBlockState s) { return !func_176552_j() && s.func_177229_b(field_176554_a) == EnumBlockHalf.TOP; }
    @Override public legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB func_185496_a(legacybridge.v1122.net.minecraft.block.state.IBlockState s, legacybridge.v1122.net.minecraft.world.IBlockAccess w, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        return func_176552_j() ? field_185505_j : top(s) ? TOP_HALF : BOTTOM_HALF;
    }
    @Override public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState s) { return func_176552_j(); }
    @Override public boolean func_149686_d(legacybridge.v1122.net.minecraft.block.state.IBlockState s) { return func_176552_j(); }
    /** isTopSolid */
    @Override public boolean func_185481_k(legacybridge.v1122.net.minecraft.block.state.IBlockState s) { return func_176552_j() || top(s); }
    @Override public int func_149745_a(java.util.Random r) { return func_176552_j() ? 2 : 1; }
    /** getStateForPlacement: the upper half when a block's underside or the upper part of a side is clicked */
    @Override public legacybridge.v1122.net.minecraft.block.state.IBlockState func_180642_a(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing facing, float hx, float hy, float hz, int meta, legacybridge.v1122.net.minecraft.entity.EntityLivingBase placer) {
        var s = super.func_180642_a(world, pos, facing, hx, hy, hz, meta, placer);
        if (func_176552_j()) return s;
        return s.func_177226_a(field_176554_a, facing != legacybridge.v1122.net.minecraft.util.EnumFacing.DOWN && (facing == legacybridge.v1122.net.minecraft.util.EnumFacing.UP || hy <= 0.5F) ? EnumBlockHalf.BOTTOM : EnumBlockHalf.TOP);
    }
    public java.lang.String func_150002_b(int p0) {
        legacybridge.facade.Stub.hit("BlockSlab.func_150002_b(I)Ljava/lang/String;");
        return null;
    }
    public boolean func_176552_j() {
        return false; // isDouble: the double-slab block says so
    }
    public legacybridge.v1122.net.minecraft.block.properties.IProperty func_176551_l() {
        legacybridge.facade.Stub.hit("BlockSlab.func_176551_l()Lnet/minecraft/block/properties/IProperty;");
        return null;
    }
    public java.lang.Comparable func_185674_a(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        legacybridge.facade.Stub.hit("BlockSlab.func_185674_a(Lnet/minecraft/item/ItemStack;)Ljava/lang/Comparable;");
        return null;
    }
    protected BlockSlab() {}

    public enum EnumBlockHalf implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        TOP, BOTTOM;
        @Override public String func_176610_l() { return name().toLowerCase(java.util.Locale.ROOT); } // "top" / "bottom", as 1.12.2
        @Override public String toString() { return func_176610_l(); }
    }
}
