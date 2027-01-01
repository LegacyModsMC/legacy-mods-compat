// Started as a GENERATED STUB (tools/stubgen); hand-implemented: LootTableManager posts it for each table it loads.
package legacybridge.v1122.net.minecraftforge.event;

import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraft.world.storage.loot.LootTable;
import legacybridge.v1122.net.minecraft.world.storage.loot.LootTableManager;

public class LootTableLoadEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private final ResourceLocation name;
    private final LootTable table;
    private final LootTableManager manager;
    public LootTableLoadEvent(ResourceLocation name, LootTable table, LootTableManager manager) { this.name = name; this.table = table; this.manager = manager; }
    public ResourceLocation getName() { return name; }
    public LootTable getTable() { return table; }
    public LootTableManager getLootTableManager() { return manager; }
    protected LootTableLoadEvent() { this(null, null, null); }
}
