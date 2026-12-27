package legacybridge.v1122.net.minecraft.world.gen;

/** Sum of Perlin octaves (Ken Perlin's public-domain "improved noise"); own implementation, not 1.12.2's exact terrain noise. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class NoiseGeneratorOctaves extends legacybridge.v1122.net.minecraft.world.gen.NoiseGenerator {
    private final int[][] perms;
    private final double[][] offsets;
    public NoiseGeneratorOctaves(java.util.Random rand, int octaves) {
        perms = new int[octaves][512];
        offsets = new double[octaves][3];
        for (int o = 0; o < octaves; o++) {
            int[] p = perms[o];
            for (int i = 0; i < 256; i++) p[i] = i;
            for (int i = 255; i > 0; i--) { int j = rand.nextInt(i + 1), t = p[i]; p[i] = p[j]; p[j] = t; }
            System.arraycopy(p, 0, p, 256, 256);
            for (int k = 0; k < 3; k++) offsets[o][k] = rand.nextDouble() * 256.0;
        }
    }
    /** generateNoiseOctaves 3D: fills xSize*ySize*zSize, index = (x*zSize+z)*ySize+y; octave i has half the frequency and twice the amplitude of i-1 */
    public double[] func_76304_a(double[] out, int xo, int yo, int zo, int xs, int ys, int zs, double xScale, double yScale, double zScale) {
        if (out == null) out = new double[xs * ys * zs];
        else java.util.Arrays.fill(out, 0, xs * ys * zs, 0.0);
        double f = 1.0;
        for (int o = 0; o < perms.length; o++, f /= 2) {
            int[] p = perms[o];
            double[] off = offsets[o];
            int n = 0;
            for (int x = 0; x < xs; x++) {
                double dx = (xo + x) * xScale * f + off[0];
                for (int z = 0; z < zs; z++) {
                    double dz = (zo + z) * zScale * f + off[2];
                    for (int y = 0; y < ys; y++)
                        out[n++] += noise(p, dx, (yo + y) * yScale * f + off[1], dz) / f;
                }
            }
        }
        return out;
    }
    /** 2D overload: a flat slab (ySize 1), index = x*zSize+z */
    public double[] func_76305_a(double[] out, int xo, int zo, int xs, int zs, double xScale, double zScale, double unused) {
        return func_76304_a(out, xo, 10, zo, xs, 1, zs, xScale, 1.0, zScale);
    }
    private static double fade(double t) { return t * t * t * (t * (t * 6 - 15) + 10); }
    private static double lerp(double t, double a, double b) { return a + t * (b - a); }
    private static double grad(int h, double x, double y, double z) {
        h &= 15;
        double u = h < 8 ? x : y, v = h < 4 ? y : h == 12 || h == 14 ? x : z;
        return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
    }
    private static double noise(int[] p, double x, double y, double z) {
        int X = (int) Math.floor(x), Y = (int) Math.floor(y), Z = (int) Math.floor(z);
        x -= X; y -= Y; z -= Z;
        X &= 255; Y &= 255; Z &= 255;
        double u = fade(x), v = fade(y), w = fade(z);
        int A = p[X] + Y, AA = p[A] + Z, AB = p[A + 1] + Z, B = p[X + 1] + Y, BA = p[B] + Z, BB = p[B + 1] + Z;
        return lerp(w, lerp(v, lerp(u, grad(p[AA], x, y, z), grad(p[BA], x - 1, y, z)),
                               lerp(u, grad(p[AB], x, y - 1, z), grad(p[BB], x - 1, y - 1, z))),
                       lerp(v, lerp(u, grad(p[AA + 1], x, y, z - 1), grad(p[BA + 1], x - 1, y, z - 1)),
                               lerp(u, grad(p[AB + 1], x, y - 1, z - 1), grad(p[BB + 1], x - 1, y - 1, z - 1))));
    }
    protected NoiseGeneratorOctaves() { perms = new int[0][]; offsets = new double[0][]; }
}
