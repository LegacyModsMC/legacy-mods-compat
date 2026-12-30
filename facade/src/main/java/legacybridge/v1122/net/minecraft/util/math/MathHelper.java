// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util.math;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class MathHelper {
    /** sin, from 1.12.2's 65536-entry table */
    public static float func_76126_a(float v) { return SIN_TABLE[(int) (v * 10430.378F) & 65535]; }
    /** cos */
    public static float func_76134_b(float v) { return SIN_TABLE[(int) (v * 10430.378F + 16384.0F) & 65535]; }
    /** floor */
    public static int func_76128_c(double v) { int i = (int) v; return v < i ? i - 1 : i; }
    /** getPositionRandom: 1.12.2's own hash */
    public static long func_180186_a(legacybridge.v1122.net.minecraft.util.math.Vec3i p0) {
        long i = (long) (p0.func_177958_n() * 3129871) ^ (long) p0.func_177952_p() * 116129781L ^ (long) p0.func_177956_o();
        return i * i * 42317861L + i * 11L;
    }
    protected MathHelper() {}
    private static final float[] SIN_TABLE = new float[65536];
    static { for (int i = 0; i < 65536; i++) SIN_TABLE[i] = (float) Math.sin(i * Math.PI * 2.0D / 65536.0D); }
    /** clamp (float) */
    public static float func_76131_a(float v, float min, float max) { return v < min ? min : v > max ? max : v; }
    /** clampedLerp */
    public static double func_151238_b(double lower, double upper, double slide) { return slide < 0 ? lower : slide > 1 ? upper : lower + (upper - lower) * slide; }
    /** wrapDegrees (float) */
    public static float func_76142_g(float v) { v %= 360F; if (v >= 180F) v -= 360F; if (v < -180F) v += 360F; return v; }
    /** wrapDegrees (double) */
    public static double func_76138_g(double v) { v %= 360D; if (v >= 180D) v -= 360D; if (v < -180D) v += 360D; return v; }
    // ---- added by tools/stubgen --merge
    /** abs */
    public static float func_76135_e(float v) { return v >= 0 ? v : -v; }
    /** ceil */
    public static int func_76143_f(double v) { int i = (int) v; return v > i ? i + 1 : i; }
    /** clamp */
    public static double func_151237_a(double v, double min, double max) { return v < min ? min : v > max ? max : v; }
    /** getInt(random, min, max) */
    public static int func_76136_a(java.util.Random r, int min, int max) { return min >= max ? min : r.nextInt(max - min + 1) + min; }
    /** smallestEncompassingPowerOfTwo */
    public static int func_151236_b(int value) {
        int i = value - 1;
        i |= i >> 1; i |= i >> 2; i |= i >> 4; i |= i >> 8; i |= i >> 16;
        return i + 1;
    }
    /** log2DeBruijn: log2 rounded up (BuildCraft sizes its packet bit fields with it) */
    public static int func_151241_e(int value) {
        value = value != 0 && (value & value - 1) == 0 ? value : func_151236_b(value);
        return DE_BRUIJN[(int) ((long) value * 125613361L >> 27) & 31];
    }
    private static final int[] DE_BRUIJN = {0, 1, 28, 2, 29, 14, 24, 3, 30, 22, 20, 15, 25, 17, 4, 8, 31, 27, 13, 23, 21, 19, 16, 7, 26, 12, 18, 6, 11, 5, 10, 9};
    // ---- added by tools/stubgen --merge
    public static float func_76133_a(double p0) { return (float) Math.sqrt(p0); }
    public static int func_76141_d(float p0) { int i = (int) p0; return p0 < i ? i - 1 : i; }
    public static int func_76130_a(int p0) { return p0 >= 0 ? p0 : -p0; }
    public static int func_76123_f(float p0) { int i = (int) p0; return p0 > i ? i + 1 : i; }
    /** clamp */
    public static int func_76125_a(int value, int min, int max) { return value < min ? min : Math.min(value, max); }
    // ---- added by tools/stubgen --merge
    /** sqrt */
    public static float func_76129_c(float p0) { return (float) Math.sqrt(p0); }
    /** atan2(y, x) */
    public static double func_181159_b(double p0, double p1) { return Math.atan2(p0, p1); }
    // ---- added by tools/stubgen --merge
    /** getInt(string, default) */
    public static int func_82715_a(java.lang.String p0, int p1) { try { return Integer.parseInt(p0); } catch (NumberFormatException | NullPointerException e) { return p1; } }
    // ---- added by tools/stubgen --merge
    public static final float field_180189_a = (float) Math.sqrt(2.0D); // SQRT_2
    // ---- added by tools/stubgen --merge
    /** roundUp(number, interval) */
    public static int func_154354_b(int p0, int p1) {
        if (p1 == 0) return 0;
        if (p0 == 0) return p1;
        if (p0 < 0) p1 *= -1;
        int i = p0 % p1;
        return i == 0 ? p0 : p0 + p1 - i;
    }
    // ---- added by tools/stubgen --merge
    /** absMax */
    public static double func_76132_a(double p0, double p1) { return Math.max(Math.abs(p0), Math.abs(p1)); }
    /** pct: where p0 sits between p1 and p2, as a fraction (1.12.2) */
    public static double func_181160_c(double p0, double p1, double p2) { return (p0 - p1) / (p2 - p1); }
    // ---- added by tools/stubgen --merge
    /** fastFloor */
    public static int func_76140_b(double p0) { return (int) (p0 + 1024.0) - 1024; }
    // ---- added by tools/stubgen --merge
    public static int func_82714_a(java.lang.String p0, int p1, int p2) {
        legacybridge.facade.Stub.hit("MathHelper.func_82714_a(Ljava/lang/String;II)I");
        return 0;
    }
}
