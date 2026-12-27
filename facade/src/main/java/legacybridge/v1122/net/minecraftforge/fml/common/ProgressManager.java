// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.common;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ProgressManager {
    public static legacybridge.v1122.net.minecraftforge.fml.common.ProgressManager.ProgressBar push(java.lang.String p0, int p1) { return new ProgressBar(); } // no loading-screen bar here: steps are accepted and dropped
    public static void pop(legacybridge.v1122.net.minecraftforge.fml.common.ProgressManager.ProgressBar p0) {}
    protected ProgressManager() {}

    public static class ProgressBar {
        public void step(java.lang.String p0) {}
        protected ProgressBar() {}
    }
}
