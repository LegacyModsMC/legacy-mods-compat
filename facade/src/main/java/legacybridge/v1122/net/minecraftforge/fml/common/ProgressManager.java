package legacybridge.v1122.net.minecraftforge.fml.common;

public class ProgressManager {
    public static ProgressManager.ProgressBar push(String p0, int p1) { return new ProgressBar(); } // no loading-screen bar here: steps are accepted and dropped
    public static void pop(ProgressManager.ProgressBar p0) {}
    protected ProgressManager() {}

    public static class ProgressBar {
        public void step(String p0) {}
        protected ProgressBar() {}
    }
}
