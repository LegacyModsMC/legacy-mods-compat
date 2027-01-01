package legacybridge.v1122.net.minecraft.world.gen.feature;

import legacybridge.v1122.net.minecraft.block.BlockTallGrass;

public class WorldGenTallGrass extends WorldGenerator {
    public WorldGenTallGrass(BlockTallGrass.EnumType p0) {
        type = p0;
    }
    private BlockTallGrass.EnumType type = BlockTallGrass.EnumType.GRASS;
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
