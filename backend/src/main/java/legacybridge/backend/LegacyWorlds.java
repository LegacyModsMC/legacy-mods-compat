package legacybridge.backend;

import legacybridge.facade.world.BridgedWorld;
import net.minecraft.server.level.ServerLevel;

import java.util.Map;
import java.util.WeakHashMap;

/** One legacy BridgedWorld per modern level: the server's, ticked with it (D16), and the client's copy (D20). */
final class LegacyWorlds {
    private LegacyWorlds() {}

    private static final Map<net.minecraft.world.level.Level, BridgedWorld> WORLDS = new WeakHashMap<>();

    /** Client levels already left. */
    private static final java.util.Set<net.minecraft.world.level.Level> GONE = java.util.Collections.newSetFromMap(new WeakHashMap<>());

    static synchronized BridgedWorld get(net.minecraft.world.level.Level level) {
        var w = WORLDS.get(level);
        if (w != null) return w;
        w = make(level);
        if (!GONE.contains(level)) WORLDS.put(level, w); // a client level's entities are taken out after it unloads: they mustn't bring its world back for good
        return w;
    }

    private static BridgedWorld make(net.minecraft.world.level.Level l) {
        return l.isClientSide() ? new legacybridge.v1122.net.minecraft.client.multiplayer.WorldClient(new NeoForgeWorldAccess(l)) : new legacybridge.v1122.net.minecraft.world.WorldServer(new NeoForgeWorldAccess(l));
    }

    /** Modern level tick end (server or client): the legacy world ticks (if legacy code ever used it). */
    static void tick(net.minecraft.world.level.Level level) {
        BridgedWorld w;
        synchronized (LegacyWorlds.class) { w = WORLDS.get(level); }
        if (w != null) w.tick();
    }

    /** A bridge block entity went away: its legacy tile entity leaves the legacy world. */
    static void removed(ServerLevel level, legacybridge.v1122.net.minecraft.tileentity.TileEntity te, boolean chunkUnload) {
        BridgedWorld w;
        synchronized (LegacyWorlds.class) { w = WORLDS.get(level); }
        te.func_145843_s(); // invalidate
        if (w != null) w.unloaded(te, chunkUnload);
    }

    /** A client block entity went away; its level may be unloaded already (its legacy world must not come back). */
    static void removedOnClient(net.minecraft.world.level.Level level, legacybridge.v1122.net.minecraft.tileentity.TileEntity te) {
        BridgedWorld w;
        synchronized (LegacyWorlds.class) { w = WORLDS.get(level); }
        if (w != null) w.legacyBridgeRemoveClientTile(te);
    }

    /** The level is gone. The map can't drop it by itself: the legacy world holds its level. */
    static synchronized void unload(net.minecraft.world.level.Level level) {
        WORLDS.remove(level);
        if (level.isClientSide()) GONE.add(level);
        LegacyMobView.unloaded(level);
        LegacyItemEntityView.unloaded(level);
        LegacyPortalTravellerView.unloaded(level);
        LegacyBridgeBlockEntity.unloaded(level);
    }

    static synchronized int count() { return WORLDS.size(); }
}
