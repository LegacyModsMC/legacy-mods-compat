// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.gen.feature;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class WorldGenBlockBlob extends legacybridge.v1122.net.minecraft.world.gen.feature.WorldGenerator {
    public WorldGenBlockBlob(legacybridge.v1122.net.minecraft.block.Block p0, int p1) {
        block = p0;
        startRadius = p1;
    }
    private legacybridge.v1122.net.minecraft.block.Block block;
    private int startRadius;
    /** generate: a boulder of three blobs on grass, dirt or stone, as 1.12.2. */
    @Override public boolean func_180709_b(legacybridge.v1122.net.minecraft.world.World world, java.util.Random rand, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        for (; pos.func_177956_o() > 3; pos = pos.func_177977_b()) {
            var b = world.func_180495_p(pos.func_177977_b()).func_177230_c();
            if (b == legacybridge.v1122.net.minecraft.init.Blocks.field_150349_c || b == legacybridge.v1122.net.minecraft.init.Blocks.field_150346_d || b == legacybridge.v1122.net.minecraft.init.Blocks.field_150348_b) break;
        }
        if (pos.func_177956_o() <= 3) return false;
        for (int i = 0; i < 3; i++) {
            int x = startRadius + rand.nextInt(2), y = startRadius + rand.nextInt(2), z = startRadius + rand.nextInt(2);
            float r = (x + y + z) * 0.333F + 0.5F;
            for (int dx = -x; dx <= x; dx++) for (int dy = -y; dy <= y; dy++) for (int dz = -z; dz <= z; dz++)
                if (dx * dx + dy * dy + dz * dz <= r * r) world.func_180501_a(pos.func_177982_a(dx, dy, dz), block.func_176223_P(), 4);
            pos = pos.func_177982_a(-(startRadius + 1) + rand.nextInt(2 + startRadius * 2), -rand.nextInt(2), -(startRadius + 1) + rand.nextInt(2 + startRadius * 2));
        }
        return true;
    }
    protected WorldGenBlockBlob() {}
}
