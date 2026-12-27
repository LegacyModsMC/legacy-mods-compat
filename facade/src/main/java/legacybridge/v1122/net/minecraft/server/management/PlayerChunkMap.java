package legacybridge.v1122.net.minecraft.server.management;

/** 1.12.2's who-watches-which-chunk map (D20), answered by the modern server's own chunk tracking. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PlayerChunkMap {
    private final legacybridge.v1122.net.minecraft.world.WorldServer field_72701_a; // world

    public PlayerChunkMap(legacybridge.v1122.net.minecraft.world.WorldServer world) { field_72701_a = world; }

    /** getEntry: the players watching that chunk (null when nobody does, as in 1.12.2). */
    public PlayerChunkMapEntry func_187301_b(int cx, int cz) {
        java.util.Set<java.util.UUID> watching = field_72701_a.legacyBridgeWatchers(cx, cz);
        if (watching.isEmpty()) return null;
        java.util.List<legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP> players = new java.util.ArrayList<>();
        for (Object o : field_72701_a.field_73010_i)
            if (o instanceof legacybridge.facade.world.BridgedPlayer p && watching.contains(p.legacyBridgeId())) players.add(p);
        return new PlayerChunkMapEntry(players, cx, cz);
    }
    // ---- added by tools/stubgen --merge
    /** isPlayerWatchingChunk */
    public boolean func_72694_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP p0, int p1, int p2) {
        return p0 instanceof legacybridge.facade.world.BridgedPlayer p && field_72701_a.legacyBridgeWatchers(p1, p2).contains(p.legacyBridgeId());
    }
    // ---- added by tools/stubgen --merge
    /** contains: somebody watches that chunk */
    public boolean func_152621_a(int p0, int p1) { return !field_72701_a.legacyBridgeWatchers(p0, p1).isEmpty(); }
}
