// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.gen.layer;

/** The first layer: land (1) in about one cell in ten and always at 0,0; the rest sea (0). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GenLayerIsland extends legacybridge.v1122.net.minecraft.world.gen.layer.GenLayer {
    public GenLayerIsland(long salt) { super(salt); }
    public int[] func_75904_a(int x, int z, int w, int h) {
        int[] out = IntCache.func_76445_a(w * h);
        for (int j = 0; j < h; j++)
            for (int i = 0; i < w; i++) {
                func_75903_a(x + i, z + j);
                out[i + j * w] = x + i == 0 && z + j == 0 || func_75902_a(10) == 0 ? 1 : 0;
            }
        return out;
    }
    protected GenLayerIsland() {}
}
