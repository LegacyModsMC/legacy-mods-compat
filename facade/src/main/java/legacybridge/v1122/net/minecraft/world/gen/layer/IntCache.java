package legacybridge.v1122.net.minecraft.world.gen.layer;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class IntCache {
    // shortcut: no array pooling, every call allocates; add a pool if biome generation shows up in profiles.
    public static int[] func_76445_a(int size) { return new int[size]; }
    protected IntCache() {}
    public static void func_76446_a() {}
}
