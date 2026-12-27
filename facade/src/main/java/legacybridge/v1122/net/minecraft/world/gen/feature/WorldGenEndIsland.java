package legacybridge.v1122.net.minecraft.world.gen.feature;

/** A small floating lump of end stone, widest on top. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class WorldGenEndIsland extends legacybridge.v1122.net.minecraft.world.gen.feature.WorldGenerator {
    public WorldGenEndIsland() { super(false); }
    @Override public boolean func_180709_b(legacybridge.v1122.net.minecraft.world.World world, java.util.Random r, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        float radius = 4 + r.nextInt(3);
        for (int down = 0; radius > 0.5F; down++, radius -= 0.5F + r.nextInt(2)) {
            int reach = (int) Math.ceil(radius);
            for (int x = -reach; x <= reach; x++) for (int z = -reach; z <= reach; z++)
                if (x * x + z * z <= (radius + 1) * (radius + 1)) func_175903_a(world, pos.func_177982_a(x, -down, z), legacybridge.v1122.net.minecraft.init.Blocks.field_150377_bs.func_176223_P());
        }
        return true;
    }
}
