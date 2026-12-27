package legacybridge.v1122.net.minecraft.world.gen;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class MapGenBase {
    /** range, in chunks, around the target chunk that can start something reaching it */
    protected int field_75040_a = 8;
    public java.util.Random field_75038_b = new java.util.Random();
    public legacybridge.v1122.net.minecraft.world.World field_75039_c;
    protected MapGenBase() {}
    /** generate: runs recursiveGenerate for every chunk within range of (x,z), each with its own per-chunk seed */
    public void func_186125_a(legacybridge.v1122.net.minecraft.world.World world, int x, int z, legacybridge.v1122.net.minecraft.world.chunk.ChunkPrimer primer) {
        int r = field_75040_a;
        field_75039_c = world;
        field_75038_b.setSeed(world.func_72905_C());
        long a = field_75038_b.nextLong() | 1, b = field_75038_b.nextLong() | 1;
        for (int cx = x - r; cx <= x + r; cx++)
            for (int cz = z - r; cz <= z + r; cz++) {
                field_75038_b.setSeed((cx * a) ^ (cz * b) ^ world.func_72905_C());
                func_180701_a(world, cx, cz, x, z, primer);
            }
    }
    /** recursiveGenerate(world, chunkX, chunkZ, originX, originZ, primer): subclasses override */
    protected void func_180701_a(legacybridge.v1122.net.minecraft.world.World world, int cx, int cz, int ox, int oz, legacybridge.v1122.net.minecraft.world.chunk.ChunkPrimer primer) {}
}
