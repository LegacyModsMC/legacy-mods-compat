package legacybridge.v1122.net.minecraft.world.gen;

public interface IChunkGenerator {
    default void func_185931_b(int p0, int p1) {
        legacybridge.facade.Stub.hit("IChunkGenerator.func_185931_b(II)V");
    }
    default void func_180514_a(legacybridge.v1122.net.minecraft.world.chunk.Chunk p0, int p1, int p2) {
        legacybridge.facade.Stub.hit("IChunkGenerator.func_180514_a(Lnet/minecraft/world/chunk/Chunk;II)V");
    }
}
