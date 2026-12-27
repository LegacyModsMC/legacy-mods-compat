// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.stats;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class StatisticsManagerServer extends legacybridge.v1122.net.minecraft.stats.StatisticsManager {
    protected StatisticsManagerServer() {}
    private java.util.UUID player;
    public static StatisticsManagerServer legacyBridgeOf(java.util.UUID player) { var m = new StatisticsManagerServer(); m.player = player; return m; }
    /** readStat: the real player's count. */
    @Override public int func_77444_a(legacybridge.v1122.net.minecraft.stats.StatBase p0) { return p0 == null ? 0 : legacybridge.facade.backend.Backend.Holder.get().stat(player, p0.field_75975_e); }
}
