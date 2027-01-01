package legacybridge.v1122.net.minecraftforge.fml.common.versioning;

import legacybridge.facade.Stub;

public interface ArtifactVersion extends Comparable<ArtifactVersion> {
    default String getLabel() {
        Stub.hit("ArtifactVersion.getLabel()Ljava/lang/String;");
        return null;
    }
    default String getVersionString() {
        Stub.hit("ArtifactVersion.getVersionString()Ljava/lang/String;");
        return null;
    }
    default boolean containsVersion(ArtifactVersion p0) {
        Stub.hit("ArtifactVersion.containsVersion(Lnet/minecraftforge/fml/common/versioning/ArtifactVersion;)Z");
        return false;
    }
    default String getRangeString() {
        Stub.hit("ArtifactVersion.getRangeString()Ljava/lang/String;");
        return null;
    }
}
