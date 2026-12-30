// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.storage.loot;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LootEntryTable extends legacybridge.v1122.net.minecraft.world.storage.loot.LootEntry {
    public LootEntryTable(legacybridge.v1122.net.minecraft.util.ResourceLocation p0, int p1, int p2, legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition[] p3, java.lang.String p4) { super(p1, p2, p3, p4); table = p0; }
    protected LootEntryTable() { table = null; }
    private final legacybridge.v1122.net.minecraft.util.ResourceLocation table;
    @Override public void legacyBridgeAdd(java.util.List<legacybridge.v1122.net.minecraft.item.ItemStack> out, java.util.Random rand, boolean byPlayer, int looting) {
        if (table != null) out.addAll(legacybridge.v1122.net.minecraft.world.World.legacyBridgeLootTables().func_186521_a(table).legacyBridgeGenerate(rand, byPlayer, looting));
    }
}
