package legacybridge.v1122.net.minecraftforge.fml.common;

public interface IWorldGenerator {
    default void generate(java.util.Random p0, int p1, int p2, legacybridge.v1122.net.minecraft.world.World p3, legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator p4, legacybridge.v1122.net.minecraft.world.chunk.IChunkProvider p5) {
        legacybridge.facade.Stub.hit("IWorldGenerator.generate(Ljava/util/Random;IILnet/minecraft/world/World;Lnet/minecraft/world/gen/IChunkGenerator;Lnet/minecraft/world/chunk/IChunkProvider;)V");
    }
}
