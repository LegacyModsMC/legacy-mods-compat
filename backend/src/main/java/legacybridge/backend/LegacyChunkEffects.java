package legacybridge.backend;

import legacybridge.v1122.net.minecraft.world.WorldProvider;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 1.12.2 asked a dimension's provider about each ticking chunk near a player, every tick (canDoLightning); Mystcraft runs an Age's
 * effects and instability there. It first wants more than 400 chunks of the Age counted, and would make them all inside the question
 * (a long freeze): they are asked for here first, one after the other, made in the background and populated as any new chunk.
 */
final class LegacyChunkEffects {
    private LegacyChunkEffects() {}

    /** Mystcraft's AgeController.MINCHUNKS. */
    private static final int COUNTED = 400;
    /** Ticks between two chunks asked for. */
    private static final int PACE = 2;
    /** How often one chunk is asked for before the walk goes on without it: a minute. */
    private static final int TRIES = 600;
    /** Where each Age's walk outward from its spawn is: x, z, the step to the next, and how often this chunk was asked for. */
    private static final Map<ServerLevel, int[]> WALKS = new WeakHashMap<>();
    /** The chunks asked for, kept loaded until the count is done. */
    private static final Map<ServerLevel, java.util.ArrayDeque<ChunkPos>> HELD = new WeakHashMap<>();
    /** A square of 25: an unexplored Age has its 400 before that. */
    private static final int HOLD = 625;
    private static final java.util.Set<Class<?>> FAILED = new java.util.HashSet<>();

    static void tick(ServerLevel level, WorldProvider provider) {
        if (FAILED.contains(provider.getClass()) || !LegacyDimensions.overrides(provider, "canDoLightning")) return;
        try {
            if (counted(provider) <= COUNTED) {
                if (level.getGameTime() % PACE == 0) countMore(level);
                return;
            }
            HELD.remove(level);
            var world = LegacyWorlds.get(level);
            var map = level.getChunkSource().chunkMap;
            var ticking = new ArrayList<LevelChunk>(); // a copy: an effect can load chunks
            map.forEachBlockTickingChunk(ticking::add);
            for (var chunk : ticking)
                if (!chunk.getData(LegacyWorldGen.PENDING) && map.anyPlayerCloseEnoughForSpawning(chunk.getPos())) provider.canDoLightning(world.func_72964_e(chunk.getPos().x(), chunk.getPos().z()));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            FAILED.add(provider.getClass());
            LegacyBridgeMod.LOG.error("legacy dimension {}: the mod's chunk effects failed; they stop until a restart", level.dimension().identifier(), e);
        }
    }

    /** The chunks of the Age Mystcraft has counted (saved with it); any other mod's dimension needs none. */
    static int counted(WorldProvider provider) throws ReflectiveOperationException {
        java.lang.reflect.Method age;
        try { age = provider.getClass().getMethod("getAgeController"); } catch (NoSuchMethodException e) { return Integer.MAX_VALUE; }
        var controller = age.invoke(provider);
        var profiler = controller.getClass().getMethod("getChunkProfiler").invoke(controller);
        return (Integer) profiler.getClass().getMethod("getCount").invoke(profiler);
    }

    /**
     * Asks for the first chunk outward from the Age's spawn that isn't there yet, until it is, and keeps those asked for before loaded with their neighbours.
     * Mystcraft counts a chunk only at the moment the last one around it is populated, if all of them are loaded then. A new one asked for each time outran
     * the generator (hundreds of chunks loaded, each without its neighbours, none populated), and one let go was missing when its outer side came: the count stood still.
     */
    static void countMore(ServerLevel level) {
        var spawn = LegacyWorlds.get(level).func_175694_M();
        var held = HELD.computeIfAbsent(level, l -> new java.util.ArrayDeque<>());
        for (int i = 0; i < 8 && !held.isEmpty(); i++) { // all of them again within 80 calls, 160 ticks; a ticket lasts 300
            var again = held.poll();
            hold(level, again);
            held.add(again);
        }
        int[] w = WALKS.computeIfAbsent(level, l -> new int[] {0, 0, 0, -1, 0});
        for (int i = 0; i < 64; i++) { // those already there cost nothing
            var at = new ChunkPos((spawn.func_177958_n() >> 4) + w[0], (spawn.func_177952_p() >> 4) + w[1]);
            var chunk = level.getChunkSource().getChunkNow(at.x(), at.z());
            if ((chunk == null || chunk.getData(LegacyWorldGen.PENDING)) && w[4]++ < TRIES) {
                hold(level, at);
                if (w[4] == 1) held.add(at);
                if (held.size() > HOLD) held.poll();
                return;
            }
            w[4] = 0;
            next(w);
        }
    }

    private static void hold(ServerLevel level, ChunkPos at) { level.getChunkSource().addTicketWithRadius(net.minecraft.server.level.TicketType.PORTAL, at, 2); }

    /** One step along a square spiral. */
    static void next(int[] w) {
        int x = w[0], z = w[1];
        if (x == z || x < 0 && x == -z || x > 0 && x == 1 - z) { int turn = w[2]; w[2] = -w[3]; w[3] = turn; }
        w[0] += w[2];
        w[1] += w[3];
    }
}
