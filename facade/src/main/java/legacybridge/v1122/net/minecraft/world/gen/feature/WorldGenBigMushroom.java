// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.gen.feature;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class WorldGenBigMushroom extends legacybridge.v1122.net.minecraft.world.gen.feature.WorldGenerator {
    public WorldGenBigMushroom() {
    }
    /**
     * generate: a brown (flat 7x7 cap) or red (domed 5x5 cap) mushroom on grass, dirt or mycelium, 1.12.2's shapes and heights.
     * shortcut: every cap face shows its skin (no pore sides); the modern block has them as properties, set them if it looks wrong.
     */
    @Override public boolean func_180709_b(legacybridge.v1122.net.minecraft.world.World world, java.util.Random rand, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        boolean brown = rand.nextBoolean();
        var cap = (brown ? legacybridge.v1122.net.minecraft.init.Blocks.field_150420_aW : legacybridge.v1122.net.minecraft.init.Blocks.field_150419_aX).func_176223_P();
        var stem = cap.func_177230_c().func_176203_a(10);
        int height = rand.nextInt(3) + 4;
        if (rand.nextInt(12) == 0) height *= 2;
        var soil = world.func_180495_p(pos.func_177977_b()).func_177230_c();
        if (soil != legacybridge.v1122.net.minecraft.init.Blocks.field_150349_c && soil != legacybridge.v1122.net.minecraft.init.Blocks.field_150346_d && soil != legacybridge.v1122.net.minecraft.init.Blocks.field_150391_bh) return false;
        for (int dy = 0; dy <= height + 1; dy++) {
            int r = dy <= 3 ? 0 : 3;
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) if (!free(world, pos.func_177982_a(dx, dy, dz))) return false;
        }
        for (int dy = brown ? height : height - 3; dy <= height; dy++) {
            int r = brown ? 3 : dy < height ? 2 : 1;
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                boolean edgeX = Math.abs(dx) == r, edgeZ = Math.abs(dz) == r;
                if (brown ? edgeX && edgeZ : dy < height && edgeX == edgeZ) continue; // no corners; a red cap's sides are hollow
                var p = pos.func_177982_a(dx, dy, dz);
                if (free(world, p)) func_175903_a(world, p, cap);
            }
        }
        for (int dy = 0; dy < height; dy++) if (free(world, pos.func_177981_b(dy))) func_175903_a(world, pos.func_177981_b(dy), stem);
        return true;
    }
    private static boolean free(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos p) {
        var s = world.func_180495_p(p);
        return world.func_175623_d(p) || s.func_177230_c().isLeaves(s, world, p);
    }
}
