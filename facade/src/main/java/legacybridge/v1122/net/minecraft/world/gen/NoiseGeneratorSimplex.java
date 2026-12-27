package legacybridge.v1122.net.minecraft.world.gen;

/** Two-dimensional simplex noise from a shuffled table; the End's and copies of its islands grow from it. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class NoiseGeneratorSimplex {
    private static final double SKEW = (Math.sqrt(3) - 1) / 2, UNSKEW = (3 - Math.sqrt(3)) / 6;
    private static final int[][] DIRECTIONS = {{1, 1}, {-1, 1}, {1, -1}, {-1, -1}, {1, 0}, {-1, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {0, 1}, {0, -1}};
    private final int[] table = new int[256];
    public final double field_151612_b, field_151613_c, field_151611_d; // its offsets; read only so the random stream matches
    public NoiseGeneratorSimplex() { this(new java.util.Random()); }
    public NoiseGeneratorSimplex(java.util.Random r) {
        field_151612_b = r.nextDouble() * 256; field_151613_c = r.nextDouble() * 256; field_151611_d = r.nextDouble() * 256;
        for (int i = 0; i < 256; i++) table[i] = i;
        for (int i = 0; i < 256; i++) { int j = i + r.nextInt(256 - i), t = table[i]; table[i] = table[j]; table[j] = t; }
    }
    private double corner(int i, int j, double x, double y) {
        double t = 0.5 - x * x - y * y;
        if (t < 0) return 0;
        int[] d = DIRECTIONS[table[(i + table[j & 255]) & 255] % 12];
        return t * t * t * t * (d[0] * x + d[1] * y);
    }
    /** getValue: about -1 to 1 */
    public double func_151605_a(double x, double y) {
        double s = (x + y) * SKEW;
        int i = (int) Math.floor(x + s), j = (int) Math.floor(y + s);
        double u = (i + j) * UNSKEW, x0 = x - i + u, y0 = y - j + u;
        int di = x0 > y0 ? 1 : 0, dj = 1 - di;
        return 70 * (corner(i, j, x0, y0) + corner(i + di, j + dj, x0 - di + UNSKEW, y0 - dj + UNSKEW) + corner(i + 1, j + 1, x0 - 1 + 2 * UNSKEW, y0 - 1 + 2 * UNSKEW));
    }
}
