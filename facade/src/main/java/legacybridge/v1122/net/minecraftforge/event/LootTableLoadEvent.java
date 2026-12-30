// Started as a GENERATED STUB (tools/stubgen); hand-implemented: LootTableManager posts it for each table it loads.
package legacybridge.v1122.net.minecraftforge.event;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LootTableLoadEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private final legacybridge.v1122.net.minecraft.util.ResourceLocation name;
    private final legacybridge.v1122.net.minecraft.world.storage.loot.LootTable table;
    private final legacybridge.v1122.net.minecraft.world.storage.loot.LootTableManager manager;
    public LootTableLoadEvent(legacybridge.v1122.net.minecraft.util.ResourceLocation name, legacybridge.v1122.net.minecraft.world.storage.loot.LootTable table, legacybridge.v1122.net.minecraft.world.storage.loot.LootTableManager manager) { this.name = name; this.table = table; this.manager = manager; }
    public legacybridge.v1122.net.minecraft.util.ResourceLocation getName() { return name; }
    public legacybridge.v1122.net.minecraft.world.storage.loot.LootTable getTable() { return table; }
    public legacybridge.v1122.net.minecraft.world.storage.loot.LootTableManager getLootTableManager() { return manager; }
    protected LootTableLoadEvent() { this(null, null, null); }
}
