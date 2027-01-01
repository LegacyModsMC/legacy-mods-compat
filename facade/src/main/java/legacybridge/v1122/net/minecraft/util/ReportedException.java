package legacybridge.v1122.net.minecraft.util;

public class ReportedException extends RuntimeException {
    public ReportedException(legacybridge.v1122.net.minecraft.crash.CrashReport p0) {
        legacybridge.facade.Stub.hit("ReportedException.<init>(Lnet/minecraft/crash/CrashReport;)V");
    }
    protected ReportedException() {}
}
