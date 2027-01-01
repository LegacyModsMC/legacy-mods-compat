package legacybridge.backend;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.level.ChunkEvent;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Legacy world generation (D18): every newly generated chunk is marked (a saved chunk attachment) and, once
 * the chunks to its east, south and south-east are loaded, the legacy world generators run for it (IC2's ores
 * and rubber trees), as 1.12.2 populated a chunk only when those neighbours existed. Chunks generated before
 * the bridge, or in a world without legacy mods, are left alone.
 */
final class LegacyWorldGen {
    private LegacyWorldGen() {}

    static AttachmentType<Boolean> PENDING;

    private static final Map<ServerLevel, Set<ChunkPos>> QUEUE = new WeakHashMap<>();
    /** At most this many chunks per level tick, to spread the work. */
    private static final int PER_TICK = 4;

    static void onChunkLoad(ChunkEvent.Load e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !(e.getChunk() instanceof net.minecraft.world.level.chunk.LevelChunk chunk)) return;
        LegacyDimensions.USED.add(level);
        if (e.isNewChunk()) chunk.setData(PENDING, true);
        if (chunk.getData(PENDING)) synchronized (QUEUE) { QUEUE.computeIfAbsent(level, k -> new LinkedHashSet<>()).add(chunk.getPos()); }
    }

    /** Really gone: its saved mark brings it back with the next Load. */
    static void onChunkUnload(ChunkEvent.Unload e) {
        if (e.getLevel() instanceof ServerLevel level) unqueue(level, e.getChunk().getPos());
    }

    static void tick(ServerLevel level) {
        // a snapshot: generating a chunk loads neighbours, whose Load events add to the queue while we walk it
        List<ChunkPos> q;
        synchronized (QUEUE) { var set = QUEUE.get(level); q = set == null || set.isEmpty() ? List.of() : new ArrayList<>(set); }
        int done = 0;
        for (ChunkPos p : q) {
            if (done >= PER_TICK) break;
            var chunk = level.getChunkSource().getChunkNow(p.x(), p.z());
            if (chunk == null) continue; // out of reach for now: it may come back without a Load event, so only onChunkUnload takes it off
            // all 8 neighbours fully loaded: populate writes into x..x+1 and the game's shape updates read one block further; a chunk still
            // generating would make this (server) thread wait for a worker that needs the legacy generator lock populate holds (deadlock, 19 Dec)
            if (!around(level, p)) continue;
            populate(level, chunk);
            done++;
        }
    }

    private static void populate(ServerLevel level, net.minecraft.world.level.chunk.LevelChunk chunk) {
        ChunkPos p = chunk.getPos();
        unqueue(level, p);
        chunk.setData(PENDING, false);
        LegacyPendingBlocks.restore(level);
        LegacyWorlds.get(level).generate(p.x(), p.z());
    }

    /** The chunk and its neighbours, made and populated before this returns: someone is about to arrive there (server thread). */
    static void populateNow(ServerLevel level, ChunkPos at) {
        // the outer ring first and whole: populating writes into and reads from the neighbours
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) level.getChunk(at.x() + dx, at.z() + dz);
        // the arrival chunk before its neighbours, as 1.12.2: their trees may stand where its portal goes
        if (level.getChunk(at.x(), at.z()).getData(PENDING)) populate(level, level.getChunk(at.x(), at.z()));
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            var chunk = level.getChunk(at.x() + dx, at.z() + dz);
            if (chunk.getData(PENDING)) populate(level, chunk);
        }
    }

    /** The chunk made and populated if it isn't yet, and kept loaded a while with its neighbours (15 s): a mod that asks for one asks for the next beside it soon. */
    static void provide(ServerLevel level, ChunkPos at) {
        var chunk = level.getChunkSource().getChunkNow(at.x(), at.z());
        if (chunk != null && !chunk.getData(PENDING)) return;
        level.getChunkSource().addTicketWithRadius(net.minecraft.server.level.TicketType.PORTAL, at, 2);
        populateNow(level, at);
    }

    private static void unqueue(ServerLevel level, ChunkPos p) { synchronized (QUEUE) { var set = QUEUE.get(level); if (set != null) set.remove(p); } }

    private static boolean around(ServerLevel level, ChunkPos p) {
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) if ((dx != 0 || dz != 0) && !loaded(level, p.x() + dx, p.z() + dz)) return false;
        return true;
    }

    private static boolean loaded(ServerLevel level, int x, int z) { return level.getChunkSource().getChunkNow(x, z) != null; }
}
