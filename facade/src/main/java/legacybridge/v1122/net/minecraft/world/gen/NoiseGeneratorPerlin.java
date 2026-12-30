// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.gen;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class NoiseGeneratorPerlin extends legacybridge.v1122.net.minecraft.world.gen.NoiseGenerator {
    public double func_151601_a(double p0, double p1) {
        // shortcut: a smooth value in -1..1, not 1.12.2's exact noise; mods only pick flowers and grass shades with it
        return Math.sin(p0 * 2.3 + Math.sin(p1 * 1.7)) * Math.cos(p1 * 1.9 + Math.sin(p0 * 1.3));
    }
    public NoiseGeneratorPerlin(java.util.Random random, int octaves) {
        this.octaves = Math.max(1, octaves);
        shiftX = random.nextDouble() * 256;
        shiftZ = random.nextDouble() * 256;
    }
    private int octaves = 1;
    private double shiftX, shiftZ;
    protected NoiseGeneratorPerlin() {}
    // ---- added by tools/stubgen --merge
    /** getRegion: a value per column, indexed x + z * width. shortcut: smooth octaves of the same range, not 1.12.2's simplex noise (surface depths differ). */
    public double[] func_151599_a(double[] out, double x, double z, int width, int depth, double scaleX, double scaleZ, double persistence) {
        if (out == null || out.length < width * depth) out = new double[width * depth];
        for (int j = 0; j < depth; j++)
            for (int i = 0; i < width; i++) {
                double sum = 0, frequency = 1;
                for (int o = 0; o < octaves; o++, frequency *= persistence)
                    sum += func_151601_a((x + i) * scaleX * frequency + shiftX, (z + j) * scaleZ * frequency + shiftZ) * 0.55 / frequency;
                out[i + j * width] = sum;
            }
        return out;
    }
}
