package legacybridge.v1122.net.minecraft.stats;

public class StatisticsManagerServer extends StatisticsManager {
    protected StatisticsManagerServer() {}
    private java.util.UUID player;
    public static StatisticsManagerServer legacyBridgeOf(java.util.UUID player) { var m = new StatisticsManagerServer(); m.player = player; return m; }
    /** readStat: the real player's count. */
    @Override public int func_77444_a(StatBase p0) { return p0 == null ? 0 : legacybridge.facade.backend.Backend.Holder.get().stat(player, p0.field_75975_e); }
}
