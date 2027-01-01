package legacybridge.v1122.net.minecraft.world.chunk;

import legacybridge.facade.Stub;

public interface IChunkProvider {
    default Chunk func_186025_d(int p0, int p1) {
        Stub.hit("IChunkProvider.func_186025_d(II)Lnet/minecraft/world/chunk/Chunk;");
        return null;
    }
    default Chunk func_186026_b(int p0, int p1) {
        Stub.hit("IChunkProvider.func_186026_b(II)Lnet/minecraft/world/chunk/Chunk;");
        return null;
    }
    default boolean func_191062_e(int p0, int p1) {
        Stub.hit("IChunkProvider.func_191062_e(II)Z");
        return false;
    }
}
