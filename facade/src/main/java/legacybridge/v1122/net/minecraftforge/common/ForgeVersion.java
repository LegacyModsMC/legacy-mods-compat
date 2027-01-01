package legacybridge.v1122.net.minecraftforge.common;

public class ForgeVersion {
    protected ForgeVersion() {}

    public static class CheckResult {
        public ForgeVersion.Status status;
        public legacybridge.v1122.net.minecraftforge.fml.common.versioning.ComparableVersion target;
        public java.util.Map changes;
        public String url;
        protected CheckResult() {}
    }

    public enum Status {
        PENDING, FAILED, UP_TO_DATE, OUTDATED, AHEAD, BETA, BETA_OUTDATED;
        // the update-notification dot; no version checks here, so nothing is ever drawn
        public boolean shouldDraw() { return false; }
        public int getSheetOffset() { return 0; }
        public boolean isAnimated() { return false; }
    }
}
