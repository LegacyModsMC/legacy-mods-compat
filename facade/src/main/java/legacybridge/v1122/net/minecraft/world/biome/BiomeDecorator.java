package legacybridge.v1122.net.minecraft.world.biome;

import legacybridge.v1122.net.minecraft.block.BlockFlower.EnumFlowerType;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;
import java.util.Random;

public class BiomeDecorator {
    public int field_76833_y; // waterlilyPerChunk
    public int field_76832_z; // treesPerChunk
    public int field_76802_A = 2; // flowersPerChunk
    public int field_76803_B = 1; // grassPerChunk
    public int field_76798_D; // mushroomsPerChunk
    public BiomeDecorator() {}
    public BiomeDecorator(boolean unused) {}

    /**
     * genDecorations for a mod's biome: its trees, flowers, grass and mushrooms, 1.12.2's counts and spots.
     * shortcut: no water lilies, reeds, cactus or pumpkins; ores, lakes and springs come from the modern biome file.
     */
    void legacyBridgeDecorate(World world, Random rand, Biome biome, BlockPos chunk) {
        int trees = field_76832_z + (rand.nextFloat() < 0.1F ? 1 : 0); // extraTreeChance
        for (int i = 0; i < trees; i++) {
            var tree = biome.func_150567_a(rand);
            if (tree == null) continue;
            tree.func_175904_e(); // setDecorationDefaults
            tree.func_180709_b(world, rand, world.func_175645_m(spot(rand, chunk)));
        }
        for (int i = 0; i < field_76802_A; i++) {
            BlockPos at = anyHeight(world, rand, chunk);
            if (at != null) scatter(world, rand, at, flower(biome.func_180623_a(rand, at)));
        }
        for (int i = 0; i < field_76803_B; i++) {
            BlockPos at = anyHeight(world, rand, chunk);
            if (at != null) biome.func_76730_b(rand).func_180709_b(world, rand, at);
        }
        for (int i = 0; i < field_76798_D; i++) {
            if (rand.nextInt(4) == 0) scatter(world, rand, world.func_175645_m(spot(rand, chunk)), Blocks.field_150338_P.func_176223_P());
            if (rand.nextInt(8) == 0) scatter(world, rand, world.func_175645_m(spot(rand, chunk)), Blocks.field_150337_Q.func_176223_P());
        }
    }

    private static BlockPos spot(Random rand, BlockPos chunk) { return chunk.func_177982_a(rand.nextInt(16) + 8, 0, rand.nextInt(16) + 8); }

    /** 1.12.2's random height up to a little above the ground, so part of the tries land on the surface; null over a hole. */
    private static BlockPos anyHeight(World world, Random rand, BlockPos chunk) {
        BlockPos top = world.func_175645_m(spot(rand, chunk));
        int y = top.func_177956_o() + 32;
        return y > 0 ? new BlockPos(top.func_177958_n(), rand.nextInt(y), top.func_177952_p()) : null;
    }

    private static IBlockState flower(EnumFlowerType type) {
        if (type == EnumFlowerType.DANDELION) return Blocks.field_150327_N.func_176223_P();
        return Blocks.field_150328_O.func_176203_a(type.ordinal() - 1); // red_flower: the metadata follows the type order
    }

    /** WorldGenFlowers/WorldGenBush: 64 tries around a spot, on grass or dirt. */
    private static void scatter(World world, Random rand, BlockPos at, IBlockState plant) {
        for (int i = 0; i < 64; i++) legacyBridgePlant(world, at.func_177982_a(rand.nextInt(8) - rand.nextInt(8), rand.nextInt(4) - rand.nextInt(4), rand.nextInt(8) - rand.nextInt(8)), plant);
    }

    /** Put a plant in the air above grass or dirt. */
    public static boolean legacyBridgePlant(World world, BlockPos p, IBlockState plant) {
        if (!world.func_175623_d(p)) return false;
        var soil = world.func_180495_p(p.func_177977_b()).func_177230_c();
        return (soil == Blocks.field_150349_c || soil == Blocks.field_150346_d) && world.func_180501_a(p, plant, 2);
    }
    public boolean field_185425_a;
    public BlockPos field_180294_c;
    public boolean field_76808_K = true; // generateFalls
}
