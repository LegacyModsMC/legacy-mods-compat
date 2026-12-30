package legacybridge.v1122.net.minecraftforge.fml.common.versioning;

/** A mod's name with either its version or a range of versions it asks for. */
public class DefaultArtifactVersion implements ArtifactVersion {
    private final String label, version;
    private final ComparableVersion order;
    private VersionRange range;
    public DefaultArtifactVersion(String version) { this("unknown", version); }
    public DefaultArtifactVersion(String label, String version) { this.label = label; this.version = version; this.order = new ComparableVersion(version); }
    public DefaultArtifactVersion(String label, VersionRange range) { this(label, range.toString()); this.range = range; }
    @Override public String getLabel() { return label; }
    @Override public String getVersionString() { return version; }
    @Override public String getRangeString() { return range == null ? "any" : range.toString(); }
    public VersionRange getRange() { return range; }
    @Override public boolean containsVersion(ArtifactVersion source) {
        if (!source.getLabel().equals(label)) return false;
        return range != null ? range.containsVersion(source) : compareTo(source) == 0;
    }
    @Override public int compareTo(ArtifactVersion o) { return order.compareTo(new ComparableVersion(o.getVersionString())); }
    @Override public boolean equals(Object o) { return o instanceof DefaultArtifactVersion a && containsVersion(a); }
    @Override public int hashCode() { return label.hashCode(); }
    @Override public String toString() { return range == null ? label : label + "@" + range; }
}
