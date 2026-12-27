// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.gen;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class NoiseGeneratorPerlin extends legacybridge.v1122.net.minecraft.world.gen.NoiseGenerator {
    public double func_151601_a(double p0, double p1) {
        // shortcut: a smooth value in -1..1, not 1.12.2's exact noise; mods only pick flowers and grass shades with it
        return Math.sin(p0 * 2.3 + Math.sin(p1 * 1.7)) * Math.cos(p1 * 1.9 + Math.sin(p0 * 1.3));
    }
    public NoiseGeneratorPerlin(java.util.Random p0, int p1) {}
    protected NoiseGeneratorPerlin() {}
}
