// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: loot tables).
package legacybridge.v1122.net.minecraft.world.storage.loot.conditions;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RandomChance implements legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition {
    public final float field_186630_a; // chance
    public RandomChance(float chance) { field_186630_a = chance; }
    protected RandomChance() { this(1F); }
    @Override public boolean legacyBridgeTest(java.util.Random rand, boolean byPlayer, int looting) { return rand.nextFloat() < field_186630_a; }
}
