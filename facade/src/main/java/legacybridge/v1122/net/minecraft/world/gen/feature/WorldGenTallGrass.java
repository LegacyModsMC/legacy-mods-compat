// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.gen.feature;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class WorldGenTallGrass extends legacybridge.v1122.net.minecraft.world.gen.feature.WorldGenerator {
    public WorldGenTallGrass(legacybridge.v1122.net.minecraft.block.BlockTallGrass.EnumType p0) {
        type = p0;
    }
    private legacybridge.v1122.net.minecraft.block.BlockTallGrass.EnumType type = legacybridge.v1122.net.minecraft.block.BlockTallGrass.EnumType.GRASS;
    /** generate: down to the ground, then 128 tries around it. */
    @Override public boolean func_180709_b(legacybridge.v1122.net.minecraft.world.World world, java.util.Random rand, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        for (var s = world.func_180495_p(pos); pos.func_177956_o() > 0 && (world.func_175623_d(pos) || s.func_177230_c().isLeaves(s, world, pos)); s = world.func_180495_p(pos)) pos = pos.func_177977_b();
        var plant = legacybridge.v1122.net.minecraft.init.Blocks.field_150329_H.func_176203_a(type.ordinal());
        for (int i = 0; i < 128; i++)
            legacybridge.v1122.net.minecraft.world.biome.BiomeDecorator.legacyBridgePlant(world, pos.func_177982_a(rand.nextInt(8) - rand.nextInt(8), rand.nextInt(4) - rand.nextInt(4), rand.nextInt(8) - rand.nextInt(8)), plant);
        return true;
    }
    protected WorldGenTallGrass() {}
}
