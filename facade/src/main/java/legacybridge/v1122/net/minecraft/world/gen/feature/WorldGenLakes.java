package legacybridge.v1122.net.minecraft.world.gen.feature;

import legacybridge.v1122.net.minecraft.block.material.Material;
import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;

/**
 * A lake as 1.12.2 dug it: four to seven overlapping ellipsoids in a 16x8x16 box, the lower half liquid and the upper half air, only where
 * the liquid would not run out. shortcut: a cold biome's lake isn't frozen at once; the game's own weather ices it over.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class WorldGenLakes extends legacybridge.v1122.net.minecraft.world.gen.feature.WorldGenerator {
    private legacybridge.v1122.net.minecraft.block.Block field_150556_a;
    public WorldGenLakes(legacybridge.v1122.net.minecraft.block.Block liquid) { field_150556_a = liquid; }
    protected WorldGenLakes() {}

    @Override public boolean func_180709_b(legacybridge.v1122.net.minecraft.world.World world, java.util.Random r, BlockPos at) {
        BlockPos ground = at.func_177982_a(-8, 0, -8);
        while (ground.func_177956_o() > 5 && world.func_175623_d(ground)) ground = ground.func_177977_b();
        if (ground.func_177956_o() <= 4) return false;
        BlockPos corner = ground.func_177982_a(0, -4, 0);
        boolean[][][] hole = new boolean[16][8][16];
        for (int n = r.nextInt(4) + 4; n > 0; n--) {
            double w = r.nextDouble() * 6 + 3, h = r.nextDouble() * 4 + 2, d = r.nextDouble() * 6 + 3;
            double cx = r.nextDouble() * (14 - w) + 1 + w / 2, cy = r.nextDouble() * (4 - h) + 2 + h / 2, cz = r.nextDouble() * (14 - d) + 1 + d / 2;
            for (int x = 1; x < 15; x++) for (int y = 1; y < 7; y++) for (int z = 1; z < 15; z++) {
                double a = (x - cx) / (w / 2), b = (y - cy) / (h / 2), c = (z - cz) / (d / 2);
                if (a * a + b * b + c * c < 1) hole[x][y][z] = true;
            }
        }
        for (int x = 0; x < 16; x++) for (int y = 0; y < 8; y++) for (int z = 0; z < 16; z++) {
            if (!shore(hole, x, y, z)) continue;
            var state = world.func_180495_p(corner.func_177982_a(x, y, z));
            var material = state.func_185904_a();
            if (y >= 4 ? material.func_76224_d() : !material.func_76220_a() && state.func_177230_c() != field_150556_a) return false;
        }
        for (int x = 0; x < 16; x++) for (int y = 0; y < 8; y++) for (int z = 0; z < 16; z++)
            if (hole[x][y][z]) world.func_180501_a(corner.func_177982_a(x, y, z), (y >= 4 ? Blocks.field_150350_a : field_150556_a).func_176223_P(), 2);
        for (int x = 0; x < 16; x++) for (int y = 4; y < 8; y++) for (int z = 0; z < 16; z++) {
            BlockPos below = corner.func_177982_a(x, y - 1, z); // dirt the hole laid bare to the sky grows over
            if (!hole[x][y][z] || world.func_180495_p(below).func_177230_c() != Blocks.field_150346_d
                    || world.func_175642_b(legacybridge.v1122.net.minecraft.world.EnumSkyBlock.SKY, corner.func_177982_a(x, y, z)) <= 0) continue;
            boolean mycelium = world.func_180494_b(below).field_76752_A.func_177230_c() == Blocks.field_150391_bh;
            world.func_180501_a(below, (mycelium ? Blocks.field_150391_bh : Blocks.field_150349_c).func_176223_P(), 2);
        }
        if (field_150556_a.func_176223_P().func_185904_a() == Material.field_151587_i) // lava: a stone bed, and stone here and there above it
            for (int x = 0; x < 16; x++) for (int y = 0; y < 8; y++) for (int z = 0; z < 16; z++) {
                BlockPos p = corner.func_177982_a(x, y, z);
                if (shore(hole, x, y, z) && (y < 4 || r.nextInt(2) != 0) && world.func_180495_p(p).func_185904_a().func_76220_a()) world.func_180501_a(p, Blocks.field_150348_b.func_176223_P(), 2);
            }
        return true;
    }

    /** Outside the hole but touching it */
    private static boolean shore(boolean[][][] hole, int x, int y, int z) {
        return !hole[x][y][z] && (x > 0 && hole[x - 1][y][z] || x < 15 && hole[x + 1][y][z] || y > 0 && hole[x][y - 1][z] || y < 7 && hole[x][y + 1][z]
                || z > 0 && hole[x][y][z - 1] || z < 15 && hole[x][y][z + 1]);
    }
}
