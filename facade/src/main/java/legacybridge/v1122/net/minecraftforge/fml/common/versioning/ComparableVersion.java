package legacybridge.v1122.net.minecraftforge.fml.common.versioning;

/** Forge's copy of Maven's version ordering. */
public class ComparableVersion implements Comparable<ComparableVersion> {
    private org.apache.maven.artifact.versioning.ComparableVersion value;
    public ComparableVersion(String version) { parseVersion(version); }
    public void parseVersion(String version) { value = new org.apache.maven.artifact.versioning.ComparableVersion(version); }
    @Override public int compareTo(ComparableVersion o) { return value.compareTo(o.value); }
    @Override public boolean equals(Object o) { return o instanceof ComparableVersion c && value.equals(c.value); }
    @Override public int hashCode() { return value.hashCode(); }
    @Override public String toString() { return value.toString(); }
}
