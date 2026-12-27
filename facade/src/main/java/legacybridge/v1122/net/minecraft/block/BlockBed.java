// 1.12.2's bed (hand-written): two halves, sleeping, spawn point.
package legacybridge.v1122.net.minecraft.block;

import legacybridge.v1122.net.minecraft.block.properties.IProperty;
import legacybridge.v1122.net.minecraft.block.properties.PropertyBool;
import legacybridge.v1122.net.minecraft.block.properties.PropertyEnum;
import legacybridge.v1122.net.minecraft.block.state.BlockStateContainer;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB;
import legacybridge.v1122.net.minecraft.util.text.TextComponentTranslation;
import legacybridge.v1122.net.minecraft.world.World;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockBed extends legacybridge.v1122.net.minecraft.block.BlockHorizontal implements legacybridge.v1122.net.minecraft.block.ITileEntityProvider {
    public static PropertyEnum field_176472_a = PropertyEnum.func_177709_a("part", BlockBed.EnumPartType.class);
    public static PropertyBool field_176471_b = PropertyBool.func_177716_a("occupied");
    private static final AxisAlignedBB SHAPE = new AxisAlignedBB(0, 0, 0, 1, 0.5625, 1);
    /** As 1.12.2: the tile-entity renderer draws the whole bed. */
    @Override public legacybridge.v1122.net.minecraft.util.EnumBlockRenderType func_149645_b(IBlockState s) { return legacybridge.v1122.net.minecraft.util.EnumBlockRenderType.ENTITYBLOCK_ANIMATED; }

    public BlockBed() {
        super(legacybridge.v1122.net.minecraft.block.material.Material.field_151580_n);
        func_180632_j(field_176227_L.func_177621_b().func_177226_a(field_185512_D, EnumFacing.NORTH).func_177226_a(field_176472_a, EnumPartType.FOOT).func_177226_a(field_176471_b, false));
    }
    @Override protected BlockStateContainer func_180661_e() { return new BlockStateContainer(this, new IProperty[] {field_185512_D, field_176472_a, field_176471_b}); }
    @Override public IBlockState func_176203_a(int meta) {
        boolean head = (meta & 8) > 0;
        return func_176223_P().func_177226_a(field_185512_D, EnumFacing.func_176731_b(meta & 3)).func_177226_a(field_176472_a, head ? EnumPartType.HEAD : EnumPartType.FOOT)
                .func_177226_a(field_176471_b, head && (meta & 4) > 0);
    }
    @Override public int func_176201_c(IBlockState s) {
        int meta = ((EnumFacing) s.func_177229_b(field_185512_D)).func_176736_b();
        if (s.func_177229_b(field_176472_a) == EnumPartType.HEAD) meta |= (Boolean) s.func_177229_b(field_176471_b) ? 12 : 8;
        return meta;
    }
    @Override public boolean func_149662_c(IBlockState s) { return false; }
    @Override public boolean func_149686_d(IBlockState s) { return false; }
    @Override public AxisAlignedBB func_185496_a(IBlockState s, legacybridge.v1122.net.minecraft.world.IBlockAccess w, BlockPos pos) { return SHAPE; }
    @Override public legacybridge.v1122.net.minecraft.block.material.EnumPushReaction func_149656_h(IBlockState s) { return legacybridge.v1122.net.minecraft.block.material.EnumPushReaction.DESTROY; }

    public boolean func_180639_a(World world, BlockPos pos, IBlockState state, EntityPlayer player, legacybridge.v1122.net.minecraft.util.EnumHand hand, EnumFacing side, float x, float y, float z) {
        if (world.field_72995_K) return true;
        if (state.func_177229_b(field_176472_a) != EnumPartType.HEAD) {
            pos = pos.func_177972_a((EnumFacing) state.func_177229_b(field_185512_D));
            state = world.func_180495_p(pos);
            if (state.func_177230_c() != this) return true;
        }
        legacybridge.v1122.net.minecraft.world.WorldProvider.WorldSleepResult where = world.field_73011_w.canSleepAt(player, pos);
        if (where == legacybridge.v1122.net.minecraft.world.WorldProvider.WorldSleepResult.BED_EXPLODES) {
            world.func_175698_g(pos);
            BlockPos foot = pos.func_177972_a(((EnumFacing) state.func_177229_b(field_185512_D)).func_176734_d());
            if (world.func_180495_p(foot).func_177230_c() == this) world.func_175698_g(foot);
            world.func_72885_a(null, pos.func_177958_n() + 0.5, pos.func_177956_o() + 0.5, pos.func_177952_p() + 0.5, 5.0F, true, true);
            return true;
        }
        if (where == legacybridge.v1122.net.minecraft.world.WorldProvider.WorldSleepResult.DENY) return true;
        if ((Boolean) state.func_177229_b(field_176471_b)) {
            for (Object o : world.field_73010_i == null ? java.util.List.of() : world.field_73010_i) {
                EntityPlayer other = (EntityPlayer) o;
                if (other.func_70608_bn() && pos.equals(other.field_71081_bT)) { player.func_146105_b(new TextComponentTranslation("tile.bed.occupied", new Object[0]), true); return true; }
            }
            state = state.func_177226_a(field_176471_b, false);
            world.func_180501_a(pos, state, 4);
        }
        EntityPlayer.SleepResult result = player.func_180469_a(pos);
        if (result == EntityPlayer.SleepResult.OK) world.func_180501_a(pos, state.func_177226_a(field_176471_b, true), 4);
        else if (result == EntityPlayer.SleepResult.NOT_POSSIBLE_NOW) player.func_146105_b(new TextComponentTranslation("tile.bed.noSleep", new Object[0]), true);
        else if (result == EntityPlayer.SleepResult.NOT_SAFE) player.func_146105_b(new TextComponentTranslation("tile.bed.notSafe", new Object[0]), true);
        else if (result == EntityPlayer.SleepResult.TOO_FAR_AWAY) player.func_146105_b(new TextComponentTranslation("tile.bed.tooFarAway", new Object[0]), true);
        return true;
    }
    /** A half without its other half goes; a head left alone drops the bed. */
    @Override public void func_189540_a(IBlockState state, World world, BlockPos pos, Block changed, BlockPos from) {
        EnumFacing facing = (EnumFacing) state.func_177229_b(field_185512_D);
        if (state.func_177229_b(field_176472_a) == EnumPartType.FOOT) {
            if (world.func_180495_p(pos.func_177972_a(facing)).func_177230_c() != this) world.func_175698_g(pos);
        } else if (world.func_180495_p(pos.func_177972_a(facing.func_176734_d())).func_177230_c() != this) {
            if (!world.field_72995_K) func_176226_b(world, pos, state, 0);
            world.func_175698_g(pos);
        }
    }
    @Override public void func_176208_a(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        if (player.field_71075_bZ.field_75098_d && state.func_177229_b(field_176472_a) == EnumPartType.FOOT) {
            BlockPos head = pos.func_177972_a((EnumFacing) state.func_177229_b(field_185512_D));
            if (world.func_180495_p(head).func_177230_c() == this) world.func_175698_g(head);
        }
    }
    public legacybridge.v1122.net.minecraft.item.Item func_180660_a(IBlockState state, java.util.Random rand, int fortune) {
        return state.func_177229_b(field_176472_a) == EnumPartType.FOOT ? legacybridge.v1122.net.minecraft.init.Items.field_190931_a : legacybridge.v1122.net.minecraft.init.Items.field_151104_aV;
    }
    @Override public boolean isBed(IBlockState state, legacybridge.v1122.net.minecraft.world.IBlockAccess world, BlockPos pos, legacybridge.v1122.net.minecraft.entity.Entity player) { return true; }
    public legacybridge.v1122.net.minecraft.tileentity.TileEntity func_149915_a(World world, int meta) { return new legacybridge.v1122.net.minecraft.tileentity.TileEntityBed(); }

    public enum EnumPartType implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        HEAD, FOOT;
        public String func_176610_l() { return this == HEAD ? "head" : "foot"; }
        @Override public String toString() { return func_176610_l(); }
    }
}
