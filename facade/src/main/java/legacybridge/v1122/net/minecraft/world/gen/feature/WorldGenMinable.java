// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.gen.feature;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class WorldGenMinable extends legacybridge.v1122.net.minecraft.world.gen.feature.WorldGenerator {
    private legacybridge.v1122.net.minecraft.block.state.IBlockState oreBlock;
    private int numberOfBlocks;
    /** what the vein may replace; null = stone, as 1.12.2's default */
    private com.google.common.base.Predicate predicate;
    public WorldGenMinable(legacybridge.v1122.net.minecraft.block.state.IBlockState state, int blockCount) { oreBlock = state; numberOfBlocks = blockCount; }

    /** generate: 1.12.2's ore vein (a lumpy line of blobs, offset +8 into the chunk being populated), replacing stone. */
    @Override public boolean func_180709_b(legacybridge.v1122.net.minecraft.world.World world, java.util.Random rand, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        float f = rand.nextFloat() * (float) Math.PI;
        double d0 = pos.func_177958_n() + 8 + Math.sin(f) * numberOfBlocks / 8.0F, d1 = pos.func_177958_n() + 8 - Math.sin(f) * numberOfBlocks / 8.0F;
        double d2 = pos.func_177952_p() + 8 + Math.cos(f) * numberOfBlocks / 8.0F, d3 = pos.func_177952_p() + 8 - Math.cos(f) * numberOfBlocks / 8.0F;
        double d4 = pos.func_177956_o() + rand.nextInt(3) - 2, d5 = pos.func_177956_o() + rand.nextInt(3) - 2;
        for (int i = 0; i < numberOfBlocks; ++i) {
            float f1 = (float) i / (float) numberOfBlocks;
            double d6 = d0 + (d1 - d0) * f1, d7 = d4 + (d5 - d4) * f1, d8 = d2 + (d3 - d2) * f1;
            double d9 = rand.nextDouble() * numberOfBlocks / 16.0D;
            double d10 = (Math.sin(Math.PI * f1) + 1.0F) * d9 + 1.0D, d11 = (Math.sin(Math.PI * f1) + 1.0F) * d9 + 1.0D;
            int j = (int) Math.floor(d6 - d10 / 2.0D), k = (int) Math.floor(d7 - d11 / 2.0D), l = (int) Math.floor(d8 - d10 / 2.0D);
            int i1 = (int) Math.floor(d6 + d10 / 2.0D), j1 = (int) Math.floor(d7 + d11 / 2.0D), k1 = (int) Math.floor(d8 + d10 / 2.0D);
            for (int l1 = j; l1 <= i1; ++l1) {
                double d12 = (l1 + 0.5D - d6) / (d10 / 2.0D);
                if (d12 * d12 >= 1.0D) continue;
                for (int i2 = k; i2 <= j1; ++i2) {
                    double d13 = (i2 + 0.5D - d7) / (d11 / 2.0D);
                    if (d12 * d12 + d13 * d13 >= 1.0D) continue;
                    for (int j2 = l; j2 <= k1; ++j2) {
                        double d14 = (j2 + 0.5D - d8) / (d10 / 2.0D);
                        if (d12 * d12 + d13 * d13 + d14 * d14 >= 1.0D) continue;
                        legacybridge.v1122.net.minecraft.util.math.BlockPos bp = new legacybridge.v1122.net.minecraft.util.math.BlockPos(l1, i2, j2);
                        if (predicate == null ? world.func_180495_p(bp).func_177230_c() == legacybridge.v1122.net.minecraft.init.Blocks.field_150348_b : predicate.apply(world.func_180495_p(bp))) world.func_180501_a(bp, oreBlock, 2);
                    }
                }
            }
        }
        return true;
    }
    protected WorldGenMinable() {}
    // ---- added by tools/stubgen --merge
    public WorldGenMinable(legacybridge.v1122.net.minecraft.block.state.IBlockState state, int blockCount, com.google.common.base.Predicate target) { this(state, blockCount); predicate = target; }
}
