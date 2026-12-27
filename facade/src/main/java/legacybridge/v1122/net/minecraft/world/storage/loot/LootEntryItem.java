// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: loot tables).
package legacybridge.v1122.net.minecraft.world.storage.loot;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LootEntryItem extends legacybridge.v1122.net.minecraft.world.storage.loot.LootEntry {
    private final legacybridge.v1122.net.minecraft.item.Item item;
    private final legacybridge.v1122.net.minecraft.world.storage.loot.functions.LootFunction[] functions;
    public LootEntryItem(legacybridge.v1122.net.minecraft.item.Item item, int weight, int quality, legacybridge.v1122.net.minecraft.world.storage.loot.functions.LootFunction[] functions, legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition[] conditions, String name) {
        super(weight, quality, conditions, name);
        this.item = item;
        this.functions = functions == null ? new legacybridge.v1122.net.minecraft.world.storage.loot.functions.LootFunction[0] : functions;
    }
    protected LootEntryItem() { this(null, 1, 0, null, null, null); }
    @Override public void legacyBridgeAdd(java.util.List<legacybridge.v1122.net.minecraft.item.ItemStack> out, java.util.Random rand, boolean byPlayer, int looting) {
        var stack = new legacybridge.v1122.net.minecraft.item.ItemStack(item);
        for (var f : functions) stack = f.legacyBridgeApply(stack, rand, byPlayer, looting);
        if (!stack.func_190926_b()) out.add(stack);
    }
}
