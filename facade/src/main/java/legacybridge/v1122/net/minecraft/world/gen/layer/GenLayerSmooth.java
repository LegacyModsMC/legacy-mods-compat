package legacybridge.v1122.net.minecraft.world.gen.layer;

/** Removes one-cell spikes: a cell whose opposite neighbours agree takes their value. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GenLayerSmooth extends legacybridge.v1122.net.minecraft.world.gen.layer.GenLayer {
    public GenLayerSmooth(long salt, legacybridge.v1122.net.minecraft.world.gen.layer.GenLayer parent) { super(salt); field_75909_a = parent; }
    public int[] func_75904_a(int x, int z, int w, int h) {
        int pw = w + 2;
        int[] in = field_75909_a.func_75904_a(x - 1, z - 1, pw, h + 2);
        int[] out = IntCache.func_76445_a(w * h);
        for (int j = 0; j < h; j++)
            for (int i = 0; i < w; i++) {
                int l = in[i + (j + 1) * pw], r = in[i + 2 + (j + 1) * pw], u = in[i + 1 + j * pw], d = in[i + 1 + (j + 2) * pw], c = in[i + 1 + (j + 1) * pw];
                func_75903_a(x + i, z + j);
                out[i + j * w] = l == r && u == d ? legacyBridgePick(l, u) : l == r ? l : u == d ? u : c;
            }
        return out;
    }
    protected GenLayerSmooth() {}
}
