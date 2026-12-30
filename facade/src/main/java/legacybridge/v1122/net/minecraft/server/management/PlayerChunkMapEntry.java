// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.server.management;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PlayerChunkMapEntry {
    public final java.util.List<legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP> field_187283_c; // players: IC2 reads it by reflection
    private final int cx, cz;
    protected PlayerChunkMapEntry() { this(new java.util.ArrayList<>(), 0, 0); }
    PlayerChunkMapEntry(java.util.List<legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP> players, int cx, int cz) { field_187283_c = players; this.cx = cx; this.cz = cz; }
    // ---- added by tools/stubgen --merge
    /** containsPlayer */
    public boolean func_187275_d(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP p) { return field_187283_c.contains(p); }
    /** hasPlayerMatchingInRange, as 1.12.2: the predicate runs for every watcher first (BuildCraft sends its tile updates from it), then the distance to the chunk centre counts. */
    public boolean func_187271_a(double range, com.google.common.base.Predicate predicate) {
        for (var p : field_187283_c) {
            double dx = cx * 16 + 8 - p.field_70165_t, dz = cz * 16 + 8 - p.field_70161_v;
            if (predicate.apply(p) && dx * dx + dz * dz < range * range) return true;
        }
        return false;
    }
    // ---- added by tools/stubgen --merge
    public void func_187267_a(legacybridge.v1122.net.minecraft.network.Packet p0) {
        // sendPacket to every watcher: a mod's raw channel packet (EnderStorage's tank level, by CodeChickenLib's PacketCustom.sendToChunk) goes out as a payload
        for (var pl : field_187283_c) legacybridge.v1122.net.minecraft.network.NetHandlerPlayServer.legacyBridgeFor(pl).func_147359_a(p0);
    }
    // ---- added by tools/stubgen --merge
    public java.util.List getWatchingPlayers() { return java.util.List.copyOf(field_187283_c); }
}
