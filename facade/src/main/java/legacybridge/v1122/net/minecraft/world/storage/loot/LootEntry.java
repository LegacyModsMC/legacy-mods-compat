// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: loot tables).
package legacybridge.v1122.net.minecraft.world.storage.loot;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class LootEntry {
    public final int field_186364_c; // weight
    public final int field_186365_d; // quality
    protected final legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition[] conditions;
    protected final String name;
    protected LootEntry() { this(1, 0, null, null); }
    protected LootEntry(int weight, int quality, legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition[] conditions, String name) { field_186364_c = weight; field_186365_d = quality; this.conditions = conditions == null ? new legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition[0] : conditions; this.name = name; }
    public String legacyBridgeName() { return name; }
    /** weight with the killer's luck (1.12.2: weight + quality * luck) */
    public int legacyBridgeWeight(float luck) { return Math.max(0, (int) Math.floor(field_186364_c + field_186365_d * luck)); }
    public boolean legacyBridgeTest(java.util.Random rand, boolean byPlayer, int looting) { for (var c : conditions) if (!c.legacyBridgeTest(rand, byPlayer, looting)) return false; return true; }
    /** the stacks this entry makes when picked */
    public void legacyBridgeAdd(java.util.List<legacybridge.v1122.net.minecraft.item.ItemStack> out, java.util.Random rand, boolean byPlayer, int looting) {
        func_186363_a(out, rand, new LootContext()); // a mod's own entry class
    }
    // ---- added by tools/stubgen --merge
    /** addLoot: what a mod's own entry overrides */
    public void func_186363_a(java.util.Collection p0, java.util.Random p1, legacybridge.v1122.net.minecraft.world.storage.loot.LootContext p2) {
        legacybridge.facade.Stub.hit("LootEntry.func_186363_a(Ljava/util/Collection;Ljava/util/Random;Lnet/minecraft/world/storage/loot/LootContext;)V");
    }
    protected void func_186362_a(com.google.gson.JsonObject p0, com.google.gson.JsonSerializationContext p1) {
        legacybridge.facade.Stub.hit("LootEntry.func_186362_a(Lcom/google/gson/JsonObject;Lcom/google/gson/JsonSerializationContext;)V");
    }
}
