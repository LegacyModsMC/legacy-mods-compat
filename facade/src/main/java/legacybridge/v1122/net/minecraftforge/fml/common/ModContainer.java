// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.common;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface ModContainer {
    default java.lang.String getModId() {
        legacybridge.facade.Stub.hit("ModContainer.getModId()Ljava/lang/String;");
        return null;
    }
    default java.io.File getSource() {
        legacybridge.facade.Stub.hit("ModContainer.getSource()Ljava/io/File;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    default java.lang.String getName() { return getModId(); }
    default java.lang.Object getMod() {
        legacybridge.facade.Stub.hit("ModContainer.getMod()Ljava/lang/Object;");
        return null;
    }
    default java.lang.String getDisplayVersion() {
        legacybridge.facade.Stub.hit("ModContainer.getDisplayVersion()Ljava/lang/String;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    default legacybridge.v1122.net.minecraftforge.fml.common.versioning.ArtifactVersion getProcessedVersion() {
        legacybridge.facade.Stub.hit("ModContainer.getProcessedVersion()Lnet/minecraftforge/fml/common/versioning/ArtifactVersion;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    default legacybridge.v1122.net.minecraftforge.fml.common.ModMetadata getMetadata() {
        legacybridge.facade.Stub.hit("ModContainer.getMetadata()Lnet/minecraftforge/fml/common/ModMetadata;");
        return null;
    }
    default java.lang.String getVersion() { var m = getMetadata(); return m == null || m.version == null ? "" : m.version; }
}
