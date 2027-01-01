package legacybridge.v1122.net.minecraft.profiler;

public class Profiler {
    /** startSection: profiling is off, as in normal 1.12.2 play (D20) */
    public void func_76320_a(String p0) {}
    /** endSection */
    public void func_76319_b() {}
    /** endStartSection */
    public void func_76318_c(String p0) {}
    public Profiler() {}
    public boolean field_76327_a;
    public void func_194340_a(java.util.function.Supplier p0) {}
    public void startSection(Class p0) {}
    public static class Result implements Comparable<Profiler.Result> {
        public double field_76332_a;
        public double field_76330_b;
        public String field_76331_c;
        public int compareTo(Profiler.Result p0) {
            legacybridge.facade.Stub.hit("Profiler$Result.compareTo(Lnet/minecraft/profiler/Profiler$Result;)I");
            return 0;
        }
        protected Result() {}
    }
}
