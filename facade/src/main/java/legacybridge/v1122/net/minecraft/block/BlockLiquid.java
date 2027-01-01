package legacybridge.v1122.net.minecraft.block;

import legacybridge.v1122.net.minecraft.block.state.IBlockState;

public abstract class BlockLiquid extends Block {
    public static final legacybridge.v1122.net.minecraft.block.properties.PropertyInteger field_176367_b = legacybridge.v1122.net.minecraft.block.properties.PropertyInteger.func_177719_a("level", 0, 15);
    /** canCollideCheck: only a source block, and only when the trace asks to hit liquids (1.12.2) */
    @Override public boolean func_176209_a(IBlockState state, boolean hitIfLiquid) { return hitIfLiquid && (Integer) state.func_177229_b(field_176367_b) == 0; }
    /** getRenderType: not a model */
    @Override public legacybridge.v1122.net.minecraft.util.EnumBlockRenderType func_149645_b(IBlockState s) { return legacybridge.v1122.net.minecraft.util.EnumBlockRenderType.LIQUID; }
    /** getLiquidHeightPercent */
    public static float func_149801_b(int meta) { if (meta >= 8) meta = 0; return (meta + 1) / 9.0F; }
    /** getBlockLiquidHeight: the liquid's surface within its block, 0..1 */
    public static float func_190973_f(IBlockState state, legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        int level = (Integer) state.func_177229_b(field_176367_b);
        return (level & 7) == 0 && world.func_180495_p(pos.func_177984_a()).func_185904_a() == legacybridge.v1122.net.minecraft.block.material.Material.field_151586_h ? 1.0F : 1.0F - func_149801_b(level);
    }
    /** getLiquidHeight: the liquid's surface y */
    public static float func_190972_g(IBlockState state, legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return pos.func_177956_o() + func_190973_f(state, world, pos); }
    protected BlockLiquid() {}
    /** isFullCube */
    public boolean func_149686_d(IBlockState p0) { return false; }
    /** isOpaqueCube */
    public boolean func_149662_c(IBlockState p0) { return false; }
}
