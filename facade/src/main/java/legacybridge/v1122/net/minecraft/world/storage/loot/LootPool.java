// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: loot tables).
package legacybridge.v1122.net.minecraft.world.storage.loot;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LootPool {
    private final java.util.List<legacybridge.v1122.net.minecraft.world.storage.loot.LootEntry> entries = new java.util.ArrayList<>();
    private final legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition[] conditions;
    private final RandomValueRange rolls, bonusRolls;
    private final String name;
    public LootPool(legacybridge.v1122.net.minecraft.world.storage.loot.LootEntry[] entries, legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition[] conditions, RandomValueRange rolls, RandomValueRange bonusRolls, String name) {
        if (entries != null) this.entries.addAll(java.util.Arrays.asList(entries));
        this.conditions = conditions == null ? new legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition[0] : conditions;
        this.rolls = rolls == null ? new RandomValueRange(1F) : rolls;
        this.bonusRolls = bonusRolls == null ? new RandomValueRange(0F) : bonusRolls;
        this.name = name;
    }
    protected LootPool() { this(null, null, null, null, null); }
    public String legacyBridgeName() { return name; }
    public void legacyBridgeAddEntry(legacybridge.v1122.net.minecraft.world.storage.loot.LootEntry e) { entries.add(e); }
    /** generateLootForPools, one pool: its conditions, then rolls picking one entry by weight each */
    public void legacyBridgeGenerate(java.util.List<legacybridge.v1122.net.minecraft.item.ItemStack> out, java.util.Random rand, boolean byPlayer, int looting) {
        for (var c : conditions) if (!c.legacyBridgeTest(rand, byPlayer, looting)) return;
        int n = rolls.legacyBridgeRollInt(rand);
        for (int i = 0; i < n; i++) {
            var live = new java.util.ArrayList<legacybridge.v1122.net.minecraft.world.storage.loot.LootEntry>();
            int total = 0;
            for (var e : entries) if (e.legacyBridgeTest(rand, byPlayer, looting)) { live.add(e); total += e.legacyBridgeWeight(0F); }
            if (live.isEmpty() || total <= 0) continue;
            int pick = rand.nextInt(total);
            for (var e : live) { pick -= e.legacyBridgeWeight(0F); if (pick < 0) { e.legacyBridgeAdd(out, rand, byPlayer, looting); break; } }
        }
    }
    // ---- added by tools/stubgen --merge
    public void addEntry(legacybridge.v1122.net.minecraft.world.storage.loot.LootEntry p0) { entries.add(p0); }
}
