// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.common;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ForgeVersion {
    public static legacybridge.v1122.net.minecraftforge.common.ForgeVersion.CheckResult getResult(legacybridge.v1122.net.minecraftforge.fml.common.ModContainer p0) {
        legacybridge.facade.Stub.hit("ForgeVersion.getResult(Lnet/minecraftforge/fml/common/ModContainer;)Lnet/minecraftforge/common/ForgeVersion$CheckResult;");
        return null;
    }
    protected ForgeVersion() {}

    public static class CheckResult {
        public legacybridge.v1122.net.minecraftforge.common.ForgeVersion.Status status;
        public legacybridge.v1122.net.minecraftforge.fml.common.versioning.ComparableVersion target;
        public java.util.Map changes;
        public java.lang.String url;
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
