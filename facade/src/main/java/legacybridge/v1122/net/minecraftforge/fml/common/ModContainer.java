package legacybridge.v1122.net.minecraftforge.fml.common;

import legacybridge.facade.Stub;

public interface ModContainer {
    default String getModId() {
        Stub.hit("ModContainer.getModId()Ljava/lang/String;");
        return null;
    }
    default java.io.File getSource() {
        Stub.hit("ModContainer.getSource()Ljava/io/File;");
        return null;
    }
    default String getName() { return getModId(); }
    default Object getMod() {
        Stub.hit("ModContainer.getMod()Ljava/lang/Object;");
        return null;
    }
    default String getDisplayVersion() {
        Stub.hit("ModContainer.getDisplayVersion()Ljava/lang/String;");
        return null;
    }
    default ModMetadata getMetadata() {
        Stub.hit("ModContainer.getMetadata()Lnet/minecraftforge/fml/common/ModMetadata;");
        return null;
    }
    default String getVersion() { var m = getMetadata(); return m == null || m.version == null ? "" : m.version; }
}
