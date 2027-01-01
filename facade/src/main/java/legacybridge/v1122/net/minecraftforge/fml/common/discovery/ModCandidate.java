package legacybridge.v1122.net.minecraftforge.fml.common.discovery;

import java.io.File;

public class ModCandidate {
    private final File file;
    ModCandidate(File file) { this.file = file; }
    protected ModCandidate() { this(null); }
    public File getModContainer() { return file; }
}
