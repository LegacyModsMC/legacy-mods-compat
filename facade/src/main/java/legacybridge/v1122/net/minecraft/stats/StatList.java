package legacybridge.v1122.net.minecraft.stats;

public class StatList {
    public static StatBase func_188055_a(legacybridge.v1122.net.minecraft.block.Block p0) {
        return null;
    }
    public StatList() {}
    public static StatBase field_188111_y;
    public static StatBase field_188084_R;
    // shortcut: no statistics are bridged; callers get null (1.12.2 also returns null for items without a stat)
    public static StatBase func_188057_b(legacybridge.v1122.net.minecraft.item.Item p0) { return null; }
    public static java.util.List field_188094_c = new java.util.concurrent.CopyOnWriteArrayList();
    public static StatBase field_188091_Y;
    public static StatBase field_188100_j = new StatBase("stat.walkOneCm", null, StatBase.field_75979_j);
    public static StatBase field_188102_l = new StatBase("stat.sprintOneCm", null, StatBase.field_75979_j);
    public static StatBase field_75946_m = new StatBase("stat.swimOneCm", null, StatBase.field_75979_j);
    public static StatBase field_75953_u = new StatBase("stat.jump", null, StatBase.field_75979_j);
    public static StatBase field_188077_K;
    public static StatBase field_188078_L;
    public static StatBase field_188079_M;
    public static StatBase field_151186_x = new StatBase("stat.animalsBred", null, StatBase.field_75980_h);
}
