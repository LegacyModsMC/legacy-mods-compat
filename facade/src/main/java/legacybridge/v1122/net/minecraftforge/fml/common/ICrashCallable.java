package legacybridge.v1122.net.minecraftforge.fml.common;

public interface ICrashCallable extends legacybridge.v1122.net.minecraft.crash.ICrashReportDetail {
    default String getLabel() {
        legacybridge.facade.Stub.hit("ICrashCallable.getLabel()Ljava/lang/String;");
        return null;
    }
}
