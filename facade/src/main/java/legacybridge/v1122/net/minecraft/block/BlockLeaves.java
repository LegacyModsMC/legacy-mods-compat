// Started as a GENERATED STUB (tools/stubgen); constructor hand-implemented. Other members are stubs.
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class BlockLeaves extends legacybridge.v1122.net.minecraft.block.Block implements legacybridge.v1122.net.minecraftforge.common.IShearable {
    public static final legacybridge.v1122.net.minecraft.block.properties.PropertyBool field_176237_a = legacybridge.v1122.net.minecraft.block.properties.PropertyBool.func_177716_a("decayable");
    public static final legacybridge.v1122.net.minecraft.block.properties.PropertyBool field_176236_b = legacybridge.v1122.net.minecraft.block.properties.PropertyBool.func_177716_a("check_decay");
    /** 1.12.2: LEAVES material, ticks randomly, hardness 0.2, light opacity 1, plant sounds */
    public BlockLeaves() {
        super(legacybridge.v1122.net.minecraft.block.material.Material.field_151584_j);
        func_149675_a(true);
        func_149711_c(0.2F);
        func_149713_g(1);
        func_149672_a(legacybridge.v1122.net.minecraft.block.SoundType.field_185850_c);
    }
    /** getItemDropped: a sapling, as 1.12.2 */
    public legacybridge.v1122.net.minecraft.item.Item func_180660_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, java.util.Random rand, int fortune) {
        return legacybridge.v1122.net.minecraft.item.Item.func_150898_a(legacybridge.v1122.net.minecraft.init.Blocks.field_150345_g);
    }
    protected int func_176232_d(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) {
        legacybridge.facade.Stub.hit("BlockLeaves.func_176232_d(Lnet/minecraft/block/state/IBlockState;)I");
        return 0;
    }
    /** isOpaqueCube: no (fancy leaves), so the faces behind show */
    public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
    public legacybridge.v1122.net.minecraft.util.BlockRenderLayer func_180664_k() {
        legacybridge.facade.Stub.hit("BlockLeaves.func_180664_k()Lnet/minecraft/util/BlockRenderLayer;");
        return null;
    }
    public legacybridge.v1122.net.minecraft.block.BlockPlanks.EnumType func_176233_b(int p0) {
        legacybridge.facade.Stub.hit("BlockLeaves.func_176233_b(I)Lnet/minecraft/block/BlockPlanks$EnumType;");
        return null;
    }
    public boolean func_176225_a(legacybridge.v1122.net.minecraft.block.state.IBlockState p0, legacybridge.v1122.net.minecraft.world.IBlockAccess p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2, legacybridge.v1122.net.minecraft.util.EnumFacing p3) {
        legacybridge.facade.Stub.hit("BlockLeaves.func_176225_a(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)Z");
        return false;
    }
    /** quantityDropped: a sapling 1 time in 20, as 1.12.2 */
    @Override public int func_149745_a(java.util.Random rand) { return rand.nextInt(20) == 0 ? 1 : 0; }
    { func_149675_a(true); } // setTickRandomly, as 1.12.2's BlockLeaves

    /**
     * updateTick: decayable leaves with no wood within 4 blocks drop their items and go. shortcut: checks on
     * every random tick (1.12.2 only checked after a log or leaf nearby was broken: CHECK_DECAY isn't set here).
     */
    @Override public void func_180650_b(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.block.state.IBlockState state, java.util.Random rand) {
        if (world.field_72995_K) return;
        try { if (!(Boolean) state.func_177229_b(field_176237_a)) return; } catch (RuntimeException e) { return; } // DECAYABLE
        for (int x = -4; x <= 4; x++) for (int y = -4; y <= 4; y++) for (int z = -4; z <= 4; z++) {
            var p = pos.func_177982_a(x, y, z);
            var s = world.func_180495_p(p);
            if (s.func_177230_c().canSustainLeaves(s, world, p)) return;
        }
        func_176226_b(world, pos, state, 0);
        world.func_175698_g(pos);
    }
    // ---- added by tools/stubgen --merge
    public boolean field_185686_c;
    protected void func_176234_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.block.state.IBlockState p2, int p3) {
        legacybridge.facade.Stub.hit("BlockLeaves.func_176234_a(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;I)V");
    }
    // ---- added by tools/stubgen --merge
    public void func_150122_b(boolean p0) {
        legacybridge.facade.Stub.hit("BlockLeaves.func_150122_b(Z)V");
    }
}
