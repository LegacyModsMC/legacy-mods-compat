package legacybridge.v1122.net.minecraftforge.fml.common.event;

public class FMLFingerprintViolationEvent extends FMLEvent {
    public java.io.File getSource() {
        legacybridge.facade.Stub.hit("FMLFingerprintViolationEvent.getSource()Ljava/io/File;");
        return null;
    }
    protected FMLFingerprintViolationEvent() {}
    public String getExpectedFingerprint() { return ""; } // never sent: the bridge doesn't check jar signatures
}
