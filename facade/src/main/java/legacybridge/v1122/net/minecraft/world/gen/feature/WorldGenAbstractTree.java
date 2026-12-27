// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.gen.feature;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class WorldGenAbstractTree extends legacybridge.v1122.net.minecraft.world.gen.feature.WorldGenerator {
    public WorldGenAbstractTree(boolean p0) {
        super(p0);
    }
    public boolean isReplaceable(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        var state = p0.func_180495_p(p1);
        var b = state.func_177230_c();
        return b.isAir(state, p0, p1) || b.isLeaves(state, p0, p1) || b == legacybridge.v1122.net.minecraft.init.Blocks.field_150349_c || b == legacybridge.v1122.net.minecraft.init.Blocks.field_150346_d || b == legacybridge.v1122.net.minecraft.init.Blocks.field_150364_r || b == legacybridge.v1122.net.minecraft.init.Blocks.field_150363_s || b == legacybridge.v1122.net.minecraft.init.Blocks.field_150345_g || b == legacybridge.v1122.net.minecraft.init.Blocks.field_150395_bd;
    }
    protected WorldGenAbstractTree() {}
}
