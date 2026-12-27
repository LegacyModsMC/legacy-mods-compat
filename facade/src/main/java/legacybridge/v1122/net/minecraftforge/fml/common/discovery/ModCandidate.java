package legacybridge.v1122.net.minecraftforge.fml.common.discovery;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModCandidate {
    private final java.io.File file;
    ModCandidate(java.io.File file) { this.file = file; }
    protected ModCandidate() { this(null); }
    public java.io.File getModContainer() { return file; }
}
