package legacybridge.facade.world;

import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;

/** A dispenser as 1.12.2's IBlockSource (the bridge runs mods' dispenser behaviours from the modern dispenser). */
public final class LegacyBlockSource implements legacybridge.v1122.net.minecraft.dispenser.IBlockSource {
    private final legacybridge.v1122.net.minecraft.world.World world;
    private final BlockPos pos;
    private final EnumFacing facing;

    public LegacyBlockSource(legacybridge.v1122.net.minecraft.world.World world, BlockPos pos, EnumFacing facing) { this.world = world; this.pos = pos; this.facing = facing; }

    /** Where the dispenser faces: ours know it; another source answers through its state's facing property. */
    public static EnumFacing facing(legacybridge.v1122.net.minecraft.dispenser.IBlockSource source) {
        if (source instanceof LegacyBlockSource s) return s.facing;
        return (EnumFacing) source.func_189992_e().func_177229_b(legacybridge.v1122.net.minecraft.block.BlockDispenser.field_176441_a);
    }

    @Override public double func_82615_a() { return pos.func_177958_n() + 0.5; }
    @Override public double func_82617_b() { return pos.func_177956_o() + 0.5; }
    @Override public double func_82616_c() { return pos.func_177952_p() + 0.5; }
    @Override public BlockPos func_180699_d() { return pos; }
    @Override public legacybridge.v1122.net.minecraft.block.state.IBlockState func_189992_e() { return world.func_180495_p(pos); }
    @Override public legacybridge.v1122.net.minecraft.tileentity.TileEntity func_150835_j() { return world.func_175625_s(pos); }
    @Override public legacybridge.v1122.net.minecraft.world.World func_82618_k() { return world; }
}
