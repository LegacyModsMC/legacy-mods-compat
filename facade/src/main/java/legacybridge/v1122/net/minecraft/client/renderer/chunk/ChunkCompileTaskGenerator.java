package legacybridge.v1122.net.minecraft.client.renderer.chunk;

public class ChunkCompileTaskGenerator implements Comparable<ChunkCompileTaskGenerator> {
    public ChunkCompileTaskGenerator(RenderChunk p0, ChunkCompileTaskGenerator.Type p1, double p2) {
        legacybridge.facade.Stub.hit("ChunkCompileTaskGenerator.<init>(Lnet/minecraft/client/renderer/chunk/RenderChunk;Lnet/minecraft/client/renderer/chunk/ChunkCompileTaskGenerator$Type;D)V");
    }
    public int compareTo(ChunkCompileTaskGenerator p0) {
        legacybridge.facade.Stub.hit("ChunkCompileTaskGenerator.compareTo(Lnet/minecraft/client/renderer/chunk/ChunkCompileTaskGenerator;)I");
        return 0;
    }
    protected ChunkCompileTaskGenerator() {}

    public enum Status {
        PENDING, COMPILING, UPLOADING, DONE;
    }

    public enum Type {
        REBUILD_CHUNK, RESORT_TRANSPARENCY;
    }
}
