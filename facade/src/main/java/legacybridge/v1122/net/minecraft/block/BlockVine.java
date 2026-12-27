// 1.12.2's vine: Tinkers' slime vines extend it.
package legacybridge.v1122.net.minecraft.block;

import legacybridge.v1122.net.minecraft.block.material.Material;
import legacybridge.v1122.net.minecraft.block.properties.IProperty;
import legacybridge.v1122.net.minecraft.block.properties.PropertyBool;
import legacybridge.v1122.net.minecraft.block.state.BlockFaceShape;
import legacybridge.v1122.net.minecraft.block.state.BlockStateContainer;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.IBlockAccess;
import legacybridge.v1122.net.minecraft.world.World;

/** shortcut: no growing or dropping off of its own (Tinkers' vines bring theirs); add updateTick and neighborChanged when a mod's vine relies on them. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockVine extends Block implements legacybridge.v1122.net.minecraftforge.common.IShearable {
    public static PropertyBool field_176277_a = PropertyBool.func_177716_a("up");
    public static PropertyBool field_176273_b = PropertyBool.func_177716_a("north");
    public static PropertyBool field_176278_M = PropertyBool.func_177716_a("east");
    public static PropertyBool field_176279_N = PropertyBool.func_177716_a("south");
    public static PropertyBool field_176280_O = PropertyBool.func_177716_a("west");
    private static final AxisAlignedBB UP = new AxisAlignedBB(0, 0.9375, 0, 1, 1, 1), WEST = new AxisAlignedBB(0, 0, 0, 0.0625, 1, 1), EAST = new AxisAlignedBB(0.9375, 0, 0, 1, 1, 1),
            NORTH = new AxisAlignedBB(0, 0, 0, 1, 1, 0.0625), SOUTH = new AxisAlignedBB(0, 0, 0.9375, 1, 1, 1), FULL = new AxisAlignedBB(0, 0, 0, 1, 1, 1);

    public BlockVine() {
        super(Material.field_151582_l);
        IBlockState s = func_176223_P();
        for (PropertyBool p : new PropertyBool[] {field_176277_a, field_176273_b, field_176278_M, field_176279_N, field_176280_O}) s = s.func_177226_a(p, false);
        func_180632_j(s);
        func_149675_a(true);
    }

    @Override protected BlockStateContainer func_180661_e() { return new BlockStateContainer(this, new IProperty[] {field_176277_a, field_176273_b, field_176278_M, field_176279_N, field_176280_O}); }
    @Override public IBlockState func_176203_a(int meta) {
        return func_176223_P().func_177226_a(field_176279_N, (meta & 1) > 0).func_177226_a(field_176280_O, (meta & 2) > 0)
                .func_177226_a(field_176273_b, (meta & 4) > 0).func_177226_a(field_176278_M, (meta & 8) > 0);
    }
    @Override public int func_176201_c(IBlockState s) {
        return (on(s, field_176279_N) ? 1 : 0) | (on(s, field_176280_O) ? 2 : 0) | (on(s, field_176273_b) ? 4 : 0) | (on(s, field_176278_M) ? 8 : 0);
    }
    private static boolean on(IBlockState s, PropertyBool p) { return (Boolean) s.func_177229_b(p); }

    /** getActualState: "up" under a solid block */
    @Override public IBlockState func_176221_a(IBlockState s, IBlockAccess w, BlockPos pos) {
        BlockPos up = pos.func_177984_a();
        return s.func_177226_a(field_176277_a, w.func_180495_p(up).func_193401_d(w, up, EnumFacing.DOWN) == BlockFaceShape.SOLID);
    }
    @Override public AxisAlignedBB func_185496_a(IBlockState s, IBlockAccess w, BlockPos pos) {
        s = func_176221_a(s, w, pos);
        int sides = 0;
        AxisAlignedBB box = FULL;
        if (on(s, field_176277_a)) { box = UP; sides++; }
        if (on(s, field_176273_b)) { box = NORTH; sides++; }
        if (on(s, field_176278_M)) { box = EAST; sides++; }
        if (on(s, field_176279_N)) { box = SOUTH; sides++; }
        if (on(s, field_176280_O)) { box = WEST; sides++; }
        return sides == 1 ? box : FULL;
    }
    /** getCollisionBoundingBox: none */
    @Override public AxisAlignedBB func_180646_a(IBlockState s, IBlockAccess w, BlockPos pos) { return null; }
    @Override public boolean func_149662_c(IBlockState s) { return false; }
    @Override public boolean func_149686_d(IBlockState s) { return false; }
    /** isReplaceable */
    @Override public boolean func_176200_f(IBlockAccess w, BlockPos pos) { return true; }
    @Override public boolean isLadder(IBlockState s, IBlockAccess w, BlockPos pos, EntityLivingBase e) { return true; }

    /** canPlaceBlockOnSide */
    @Override public boolean func_176198_a(World w, BlockPos pos, EnumFacing side) { return side != EnumFacing.DOWN && side != EnumFacing.UP && func_193395_a(w, pos, side); }
    /** canAttachTo */
    public boolean func_193395_a(World w, BlockPos pos, EnumFacing side) {
        Block above = w.func_180495_p(pos.func_177984_a()).func_177230_c();
        return holds(w, pos.func_177972_a(side.func_176734_d()), side) && (above == Blocks.field_150350_a || above == Blocks.field_150395_bd || holds(w, pos.func_177984_a(), EnumFacing.UP));
    }
    private static boolean holds(World w, BlockPos pos, EnumFacing side) {
        IBlockState s = w.func_180495_p(pos);
        return s.func_193401_d(w, pos, side) == BlockFaceShape.SOLID && !func_193397_e(s.func_177230_c());
    }
    /** isExceptBlockForAttaching */
    protected static boolean func_193397_e(Block b) {
        var id = b.getRegistryName();
        if (id == null || !id.func_110624_b().equals("minecraft")) return false;
        String n = id.func_110623_a();
        return n.endsWith("shulker_box") || java.util.Set.of("beacon", "cauldron", "glass", "stained_glass", "piston", "sticky_piston", "piston_head", "trapdoor").contains(n);
    }
    /** getStateForPlacement */
    @Override public IBlockState func_180642_a(World w, BlockPos pos, EnumFacing side, float hx, float hy, float hz, int meta, EntityLivingBase placer) {
        IBlockState s = func_176223_P();
        return side.func_176740_k() == EnumFacing.Axis.Y ? s : s.func_177226_a(func_176267_a(side.func_176734_d()), true);
    }
    /** getPropertyFor */
    public static PropertyBool func_176267_a(EnumFacing side) {
        return switch (side) {
            case UP -> field_176277_a;
            case NORTH -> field_176273_b;
            case SOUTH -> field_176279_N;
            case WEST -> field_176280_O;
            case EAST -> field_176278_M;
            default -> throw new IllegalArgumentException(side + " is an invalid choice");
        };
    }
    /** getNumGrownFaces */
    public static int func_176268_d(IBlockState s) {
        int n = 0;
        for (Object p : s.func_177228_b().keySet()) if ((Boolean) s.func_177229_b((IProperty) p)) n++;
        return n;
    }
    /** quantityDropped: shears only */
    @Override public int func_149745_a(java.util.Random r) { return 0; }
}
