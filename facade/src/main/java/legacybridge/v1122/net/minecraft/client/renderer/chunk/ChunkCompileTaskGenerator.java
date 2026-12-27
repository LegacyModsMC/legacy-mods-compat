// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer.chunk;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ChunkCompileTaskGenerator implements java.lang.Comparable<legacybridge.v1122.net.minecraft.client.renderer.chunk.ChunkCompileTaskGenerator> {
    public ChunkCompileTaskGenerator(legacybridge.v1122.net.minecraft.client.renderer.chunk.RenderChunk p0, legacybridge.v1122.net.minecraft.client.renderer.chunk.ChunkCompileTaskGenerator.Type p1, double p2) {
        legacybridge.facade.Stub.hit("ChunkCompileTaskGenerator.<init>(Lnet/minecraft/client/renderer/chunk/RenderChunk;Lnet/minecraft/client/renderer/chunk/ChunkCompileTaskGenerator$Type;D)V");
    }
    public legacybridge.v1122.net.minecraft.client.renderer.chunk.ChunkCompileTaskGenerator.Status func_178546_a() {
        legacybridge.facade.Stub.hit("ChunkCompileTaskGenerator.func_178546_a()Lnet/minecraft/client/renderer/chunk/ChunkCompileTaskGenerator$Status;");
        return null;
    }
    public void func_178543_a(legacybridge.v1122.net.minecraft.client.renderer.chunk.CompiledChunk p0) {
        legacybridge.facade.Stub.hit("ChunkCompileTaskGenerator.func_178543_a(Lnet/minecraft/client/renderer/chunk/CompiledChunk;)V");
    }
    public legacybridge.v1122.net.minecraft.client.renderer.RegionRenderCacheBuilder func_178545_d() {
        legacybridge.facade.Stub.hit("ChunkCompileTaskGenerator.func_178545_d()Lnet/minecraft/client/renderer/RegionRenderCacheBuilder;");
        return null;
    }
    public void func_178542_e() {
        legacybridge.facade.Stub.hit("ChunkCompileTaskGenerator.func_178542_e()V");
    }
    public java.util.concurrent.locks.ReentrantLock func_178540_f() {
        legacybridge.facade.Stub.hit("ChunkCompileTaskGenerator.func_178540_f()Ljava/util/concurrent/locks/ReentrantLock;");
        return null;
    }
    public int compareTo(legacybridge.v1122.net.minecraft.client.renderer.chunk.ChunkCompileTaskGenerator p0) {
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
