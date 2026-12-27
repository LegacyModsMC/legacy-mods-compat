package legacybridge.backend;

import net.minecraft.server.level.ServerLevel;

/**
 * The smoke world is kept between runs and a setup's clearing of its arena runs in the tick it forces the chunk, before the chunk's saved
 * entities are loaded; so every run's pechs, crawlers and chickens piled up (18 pechs on the wand spot, 348 crawlers on the taint spot) and
 * swallow the wand's touch trace or crowd the checks. Each section calls this before it releases its chunks: no mob stays in the saved world.
 */
final class LegacySmokeStrays {
    private LegacySmokeStrays() {}

    static int clear(ServerLevel level, java.util.List<long[]> forced) {
        int n = 0;
        for (long[] c : forced) {
            int x = (int) c[0] << 4, z = (int) c[1] << 4;
            for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(x, level.getMinY(), z, x + 16, level.getMaxY(), z + 16)))
                if (!(e instanceof net.minecraft.world.entity.player.Player)) { e.discard(); n++; } // legacy mobs are LegacyBridgeEntity, not Mob
        }
        return n;
    }
}
