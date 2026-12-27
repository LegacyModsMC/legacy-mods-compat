package legacybridge.v1122.net.minecraft.world.gen.layer;

/** Zooms x4 with jittered cell centres so borders become irregular (nearest of the 4 surrounding centres wins). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GenLayerVoronoiZoom extends legacybridge.v1122.net.minecraft.world.gen.layer.GenLayer {
    public GenLayerVoronoiZoom(long salt, legacybridge.v1122.net.minecraft.world.gen.layer.GenLayer parent) { super(salt); field_75909_a = parent; }
    public int[] func_75904_a(int x, int z, int w, int h) {
        int px = x >> 2, pz = z >> 2, pw = ((x + w - 1) >> 2) - px + 2, ph = ((z + h - 1) >> 2) - pz + 2;
        int[] in = field_75909_a.func_75904_a(px, pz, pw, ph);
        double[] jx = new double[pw * ph], jz = new double[pw * ph];
        for (int j = 0; j < ph; j++)
            for (int i = 0; i < pw; i++) {
                func_75903_a(px + i, pz + j);
                jx[i + j * pw] = (px + i) * 4 + (func_75902_a(1024) / 1024.0 - 0.5) * 3.6;
                jz[i + j * pw] = (pz + j) * 4 + (func_75902_a(1024) / 1024.0 - 0.5) * 3.6;
            }
        int[] out = IntCache.func_76445_a(w * h);
        for (int j = 0; j < h; j++)
            for (int i = 0; i < w; i++) {
                int X = x + i, Z = z + j, cx = (X >> 2) - px, cz = (Z >> 2) - pz, best = -1;
                double bd = Double.MAX_VALUE;
                for (int k = 0; k < 4; k++) {
                    int n = cx + (k & 1) + (cz + (k >> 1)) * pw;
                    double dx = X - jx[n], dz = Z - jz[n], dd = dx * dx + dz * dz;
                    if (dd < bd) { bd = dd; best = n; }
                }
                out[i + j * w] = in[best];
            }
        return out;
    }
    protected GenLayerVoronoiZoom() {}
}
