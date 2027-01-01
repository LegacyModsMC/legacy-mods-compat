package legacybridge.v1122.net.minecraft.world.storage.loot;

public class LootEntryTable extends LootEntry {
    public LootEntryTable(legacybridge.v1122.net.minecraft.util.ResourceLocation p0, int p1, int p2, legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition[] p3, String p4) { super(p1, p2, p3, p4); table = p0; }
    protected LootEntryTable() { table = null; }
    private final legacybridge.v1122.net.minecraft.util.ResourceLocation table;
    @Override public void legacyBridgeAdd(java.util.List<legacybridge.v1122.net.minecraft.item.ItemStack> out, java.util.Random rand, boolean byPlayer, int looting) {
        if (table != null) out.addAll(legacybridge.v1122.net.minecraft.world.World.legacyBridgeLootTables().func_186521_a(table).legacyBridgeGenerate(rand, byPlayer, looting));
    }
}
