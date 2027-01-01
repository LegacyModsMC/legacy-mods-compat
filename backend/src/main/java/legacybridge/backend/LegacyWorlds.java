package legacybridge.backend;

import legacybridge.facade.world.BridgedWorld;
import net.minecraft.server.level.ServerLevel;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.level.Level;

/** One legacy BridgedWorld per modern level: the server's, ticked with it (D16), and the client's copy (D20). */
final class LegacyWorlds {
    private LegacyWorlds() {}

    private static final Map<Level, BridgedWorld> WORLDS = new WeakHashMap<>();

    /** Client levels already left. */
    private static final java.util.Set<Level> GONE = java.util.Collections.newSetFromMap(new WeakHashMap<>());

    static synchronized BridgedWorld get(Level level) {
        var w = WORLDS.get(level);
        if (w != null) return w;
        w = make(level);
        if (!GONE.contains(level)) WORLDS.put(level, w); // a client level's entities are taken out after it unloads: they mustn't bring its world back for good
        return w;
    }

    /** The level a legacy world stands for; null for a mod's own dummy world. */
    static synchronized Level modern(legacybridge.v1122.net.minecraft.world.World world) {
        for (var e : WORLDS.entrySet()) if (e.getValue() == world) return e.getKey();
        return null;
    }

    private static BridgedWorld make(Level l) {
        return l.isClientSide() ? new legacybridge.v1122.net.minecraft.client.multiplayer.WorldClient(new NeoForgeWorldAccess(l)) : new legacybridge.v1122.net.minecraft.world.WorldServer(new NeoForgeWorldAccess(l));
    }

    /** Modern level tick end (server or client): the legacy world ticks (if legacy code ever used it). */
    static void tick(Level level) {
        BridgedWorld w;
        synchronized (LegacyWorlds.class) { w = WORLDS.get(level); }
        if (w != null) withTouching(level, w::tick);
    }

    /** Server thread: players inside a machine's block since its world last ticked. */
    static final java.util.Set<net.minecraft.server.level.ServerPlayer> TOUCHING = new java.util.LinkedHashSet<>();

    /** The machines tick with those players' whole inventories lent to them: one may change any slot (IC2's charge pads charge what's in the bag). */
    static void withTouching(Level level, Runnable ticks) {
        var back = new java.util.ArrayList<Runnable>();
        if (!level.isClientSide()) TOUCHING.removeIf(p -> {
            if (p.level() != level && !p.isRemoved()) return false; // its own level's turn
            if (p.isRemoved() || p.isDeadOrDying()) return true;
            var lp = LegacyMenus.player(p);
            var before = LegacyMenus.syncInventory(p, lp);
            back.add(() -> LegacyMenus.applyInventory(p, lp, before, -1));
            return true;
        });
        try { ticks.run(); } finally { back.forEach(Runnable::run); }
    }

    /** A bridge block entity went away: its legacy tile entity leaves the legacy world. */
    static void removed(ServerLevel level, legacybridge.v1122.net.minecraft.tileentity.TileEntity te, boolean chunkUnload) {
        BridgedWorld w;
        synchronized (LegacyWorlds.class) { w = WORLDS.get(level); }
        // a stopping server only saves: 1.12.2 invalidated nothing then, and mods have dropped their networks by now (a throw here loses the chunk)
        // shortcut: an unload during play still invalidates, which 1.12.2 didn't either; change it when a mod loses something over it
        if (level.getServer().isRunning()) te.func_145843_s();
        if (w != null) w.unloaded(te, chunkUnload);
    }

    /** A client block entity went away; its level may be unloaded already (its legacy world must not come back). */
    static void removedOnClient(Level level, legacybridge.v1122.net.minecraft.tileentity.TileEntity te) {
        BridgedWorld w;
        synchronized (LegacyWorlds.class) { w = WORLDS.get(level); }
        if (w != null) w.legacyBridgeRemoveClientTile(te);
    }

    /** The level is gone. The map can't drop it by itself: the legacy world holds its level. */
    static synchronized void unload(Level level) {
        WORLDS.remove(level);
        if (level.isClientSide()) GONE.add(level);
        var last = NeoForgeWorldAccess.LAST_SPAWNED;
        if (last != null && last.level() == level) NeoForgeWorldAccess.LAST_SPAWNED = null; // it would keep the level in memory
        LegacyMobView.unloaded(level);
        LegacyItemEntityView.unloaded(level);
        LegacyPortalTravellerView.unloaded(level);
        LegacyBridgeBlockEntity.unloaded(level);
    }

    static synchronized int count() { return WORLDS.size(); }
}
