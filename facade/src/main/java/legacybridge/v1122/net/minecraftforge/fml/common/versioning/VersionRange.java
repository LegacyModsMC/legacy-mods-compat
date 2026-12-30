package legacybridge.v1122.net.minecraftforge.fml.common.versioning;

import org.apache.maven.artifact.versioning.InvalidVersionSpecificationException;

/** Maven version ranges ("[1.0,2.0)"), which Forge copied. */
public class VersionRange {
    private final org.apache.maven.artifact.versioning.VersionRange range;
    private VersionRange(org.apache.maven.artifact.versioning.VersionRange range) { this.range = range; }
    public static VersionRange createFromVersionSpec(String spec) {
        if (spec == null) return null;
        try { return new VersionRange(org.apache.maven.artifact.versioning.VersionRange.createFromVersionSpec(spec)); }
        catch (InvalidVersionSpecificationException e) { throw new IllegalArgumentException("bad version range " + spec, e); }
    }
    public boolean containsVersion(ArtifactVersion v) { return range.containsVersion(new org.apache.maven.artifact.versioning.DefaultArtifactVersion(v.getVersionString())); }
    @Override public String toString() { return range.toString(); }
}
