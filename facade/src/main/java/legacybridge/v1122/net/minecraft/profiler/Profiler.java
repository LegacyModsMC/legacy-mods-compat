// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.profiler;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Profiler {
    /** startSection: profiling is off, as in normal 1.12.2 play (D20) */
    public void func_76320_a(java.lang.String p0) {}
    /** endSection */
    public void func_76319_b() {}
    /** endStartSection */
    public void func_76318_c(java.lang.String p0) {}
    public Profiler() {}
    // ---- added by tools/stubgen --merge
    public boolean field_76327_a;
    public void func_194340_a(java.util.function.Supplier p0) {}
    public java.util.List func_76321_b(java.lang.String p0) {
        legacybridge.facade.Stub.hit("Profiler.func_76321_b(Ljava/lang/String;)Ljava/util/List;");
        return null;
    }
    public void startSection(java.lang.Class p0) {}
    public static class Result implements java.lang.Comparable<legacybridge.v1122.net.minecraft.profiler.Profiler.Result> {
        public double field_76332_a;
        public double field_76330_b;
        public java.lang.String field_76331_c;
        public int compareTo(legacybridge.v1122.net.minecraft.profiler.Profiler.Result p0) {
            legacybridge.facade.Stub.hit("Profiler$Result.compareTo(Lnet/minecraft/profiler/Profiler$Result;)I");
            return 0;
        }
        protected Result() {}
    }
}
