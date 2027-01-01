package legacybridge.v1122.net.minecraft.world.gen.feature;

import legacybridge.v1122.net.minecraft.init.Blocks;

public abstract class WorldGenAbstractTree extends WorldGenerator {
    public WorldGenAbstractTree(boolean p0) {
        super(p0);
    }
    public boolean isReplaceable(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        var state = p0.func_180495_p(p1);
        var b = state.func_177230_c();
        return b.isAir(state, p0, p1) || b.isLeaves(state, p0, p1) || b == Blocks.field_150349_c || b == Blocks.field_150346_d || b == Blocks.field_150364_r || b == Blocks.field_150363_s || b == Blocks.field_150345_g || b == Blocks.field_150395_bd;
    }
    protected WorldGenAbstractTree() {}
}
