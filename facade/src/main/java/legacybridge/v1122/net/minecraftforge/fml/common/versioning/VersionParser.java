package legacybridge.v1122.net.minecraftforge.fml.common.versioning;

public class VersionParser {
    public static ArtifactVersion parseVersionReference(String ref) {
        int at = ref.indexOf('@');
        return at < 0 ? new DefaultArtifactVersion(ref, VersionRange.createFromVersionSpec("[0,)"))
                : new DefaultArtifactVersion(ref.substring(0, at), VersionRange.createFromVersionSpec(ref.substring(at + 1)));
    }
    public static VersionRange parseRange(String spec) { return VersionRange.createFromVersionSpec(spec); }
    protected VersionParser() {}
}
