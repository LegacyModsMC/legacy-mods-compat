package legacybridge.v1122.net.minecraft.client.resources;

public class FileResourcePack extends AbstractResourcePack implements java.io.Closeable {
    public FileResourcePack(java.io.File p0) {
        legacybridge.facade.Stub.hit("FileResourcePack.<init>(Ljava/io/File;)V");
    }
    public void close() {
        legacybridge.facade.Stub.hit("FileResourcePack.close()V");
    }
    protected FileResourcePack() {}
}
