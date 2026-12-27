// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: loot tables).
package legacybridge.v1122.net.minecraft.world.storage.loot.conditions;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RandomChanceWithLooting implements legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition {
    private final float chance, multiplier;
    public RandomChanceWithLooting(float chance, float lootingMultiplier) { this.chance = chance; this.multiplier = lootingMultiplier; }
    protected RandomChanceWithLooting() { this(1F, 0F); }
    @Override public boolean legacyBridgeTest(java.util.Random rand, boolean byPlayer, int looting) { return rand.nextFloat() < chance + looting * multiplier; }
}
