// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: loot tables).
package legacybridge.v1122.net.minecraft.world.storage.loot.functions;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SetCount extends legacybridge.v1122.net.minecraft.world.storage.loot.functions.LootFunction {
    private final legacybridge.v1122.net.minecraft.world.storage.loot.RandomValueRange count;
    private final boolean looting;
    public SetCount(legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition[] conditions, legacybridge.v1122.net.minecraft.world.storage.loot.RandomValueRange count, boolean addLooting) { super(conditions); this.count = count; this.looting = addLooting; }
    protected SetCount() { this(null, null, false); }
    /** set_count replaces the count; looting_enchant adds per looting level (1.12.2's LootingEnchantBonus) */
    @Override protected legacybridge.v1122.net.minecraft.item.ItemStack run(legacybridge.v1122.net.minecraft.item.ItemStack stack, java.util.Random rand, int level) {
        int n = looting ? stack.func_190916_E() + (int) (level * count.legacyBridgeRoll(rand)) : count.legacyBridgeRollInt(rand);
        stack.func_190920_e(Math.max(0, n));
        return stack;
    }
}
