package legacybridge.v1122.net.minecraft.world.gen.layer;

/** A biome-map layer: parent layers are sampled and transformed. Seed mixing is our own, not 1.12.2's exact bit pattern. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class GenLayer {
    public legacybridge.v1122.net.minecraft.world.gen.layer.GenLayer field_75909_a;
    private long worldGenSeed;
    private long chunkSeed;
    private long baseSeed;
    public GenLayer(long salt) { baseSeed = mix(salt, salt * 31 + 7); }
    private static long mix(long a, long b) {
        long z = a * 0x9E3779B97F4A7C15L + b;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
    /** initWorldGenSeed: seeds this layer and its parents */
    public void func_75905_a(long seed) {
        worldGenSeed = mix(seed, baseSeed);
        if (field_75909_a != null) field_75909_a.func_75905_a(seed);
    }
    /** initChunkSeed: a deterministic random stream for the cell x,z */
    public void func_75903_a(long x, long z) { chunkSeed = mix(mix(worldGenSeed, x), z); }
    /** nextInt(bound) from the chunk seed stream */
    protected int func_75902_a(int bound) {
        chunkSeed = mix(chunkSeed, worldGenSeed);
        int i = (int) ((chunkSeed >>> 24) % bound);
        return i < 0 ? i + bound : i;
    }
    /** getInts(areaX, areaY, width, height) */
    public int[] func_75904_a(int x, int z, int w, int h) { return field_75909_a != null ? field_75909_a.func_75904_a(x, z, w, h) : IntCache.func_76445_a(w * h); }
    protected GenLayer() {}
    /** choose one of two values at random */
    protected int legacyBridgePick(int a, int b) { return func_75902_a(2) == 0 ? a : b; }
    // ---- added by tools/stubgen --merge
    /** selectRandom */
    protected int func_151619_a(int[] values) { return values[func_75902_a(values.length)]; }
    /** selectModeOrRandom: the value more of the four share than any other, else one of them. */
    protected int func_151617_b(int a, int b, int c, int d) {
        int[] all = {a, b, c, d};
        int best = 0, count = 1;
        boolean tie = false;
        for (int v : all) {
            int n = 0;
            for (int o : all) if (o == v) n++;
            if (n > count) { best = v; count = n; tie = false; }
            else if (n == count && n > 1 && v != best) tie = true;
        }
        return count > 1 && !tie ? best : func_151619_a(all);
    }
}
