package legacybridge.facade.world;

import legacybridge.v1122.net.minecraft.util.math.BlockPos;

/** A block view that knows today's blended biome colours (the client's, while it builds a chunk's picture). */
public interface BiomeTints {
    int grass(BlockPos pos);
    int foliage(BlockPos pos);
}
