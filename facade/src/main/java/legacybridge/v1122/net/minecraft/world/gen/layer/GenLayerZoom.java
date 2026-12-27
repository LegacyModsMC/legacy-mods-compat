package legacybridge.v1122.net.minecraft.world.gen.layer;

/** Doubles the resolution: each parent cell becomes 2x2 cells, picking from the parent corners at random. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GenLayerZoom extends legacybridge.v1122.net.minecraft.world.gen.layer.GenLayer {
    public GenLayerZoom(long salt, legacybridge.v1122.net.minecraft.world.gen.layer.GenLayer parent) { super(salt); field_75909_a = parent; }
    public int[] func_75904_a(int x, int z, int w, int h) {
        int px = x >> 1, pz = z >> 1, pw = ((x + w - 1) >> 1) - px + 2, ph = ((z + h - 1) >> 1) - pz + 2;
        int[] in = field_75909_a.func_75904_a(px, pz, pw, ph);
        int[] out = IntCache.func_76445_a(w * h);
        for (int j = 0; j < h; j++)
            for (int i = 0; i < w; i++) {
                int X = x + i, Z = z + j, cx = X >> 1, cz = Z >> 1;
                int a = in[(cx - px) + (cz - pz) * pw], b = in[cx + 1 - px + (cz - pz) * pw];
                int c = in[(cx - px) + (cz + 1 - pz) * pw], d = in[cx + 1 - px + (cz + 1 - pz) * pw];
                func_75903_a(cx, cz);
                int pickX = legacyBridgePick(a, b), pickZ = legacyBridgePick(a, c);
                int[] all = {a, b, c, d};
                int any = all[func_75902_a(4)];
                out[i + j * w] = (X & 1) == 0 ? ((Z & 1) == 0 ? a : pickZ) : ((Z & 1) == 0 ? pickX : any);
            }
        return out;
    }
    /** magnify: n stacked zooms */
    public static legacybridge.v1122.net.minecraft.world.gen.layer.GenLayer func_75915_a(long salt, legacybridge.v1122.net.minecraft.world.gen.layer.GenLayer layer, int n) {
        for (int i = 0; i < n; i++) layer = new GenLayerZoom(salt + i, layer);
        return layer;
    }
    protected GenLayerZoom() {}
}
