// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: loot tables).
package legacybridge.v1122.net.minecraft.world.storage.loot;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LootTableManager {
    private static final java.util.List<ClassLoader> LOADERS = new java.util.concurrent.CopyOnWriteArrayList<>();
    private final java.util.Map<legacybridge.v1122.net.minecraft.util.ResourceLocation, LootTable> tables = new java.util.concurrent.ConcurrentHashMap<>(), additions = new java.util.concurrent.ConcurrentHashMap<>();
    /** The one vanilla mob table a target mod's mob uses (small slimes): 0 to 2 slime balls, looting adds. shortcut: other vanilla tables are empty, add them when a mod's mob names one */
    private static final String SLIME = """
            {"pools":[{"rolls":1,"entries":[{"name":"minecraft:slime_ball","functions":[
            {"function":"set_count","count":{"min":0,"max":2}},{"function":"looting_enchant","count":{"min":0,"max":1}}]}]}]}""";
    public LootTableManager() {}
    /** A mod's class loader: its jar's assets/<ns>/loot_tables/*.json are searched (a mod registering an entity is one). */
    public static void legacyBridgeAddLoader(ClassLoader cl) { if (cl != null && !LOADERS.contains(cl)) LOADERS.add(cl); }
    /** getLootTableFromLocation: the mod's JSON table, else an empty one (1.12.2 returned LootTable.EMPTY_LOOT_TABLE) */
    public legacybridge.v1122.net.minecraft.world.storage.loot.LootTable func_186521_a(legacybridge.v1122.net.minecraft.util.ResourceLocation id) {
        var known = tables.get(id);
        if (known != null) return known;
        java.util.function.Function<legacybridge.v1122.net.minecraft.util.ResourceLocation, LootTable> read = k -> {
            String path = "assets/" + k.func_110624_b() + "/loot_tables/" + k.func_110623_a() + ".json";
            for (ClassLoader cl : LOADERS) {
                try (var in = legacybridge.facade.Compat.getResourceAsStream(cl, path)) {
                    if (in != null) return LootTable.legacyBridgeParse(com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject(), this);
                } catch (java.io.IOException | RuntimeException e) {
                    org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("legacy loot table {} is unreadable", k, e);
                }
            }
            if (k.toString().equals("minecraft:entities/slime")) return LootTable.legacyBridgeParse(com.google.gson.JsonParser.parseString(SLIME).getAsJsonObject(), this);
            return standIn(k);
        };
        return loaded(tables, id, read.apply(id));
    }
    /**
     * What mods add to a vanilla table the game rolls itself: an empty stand-in (none of the bridge's own vanilla contents, such as
     * the slime balls above) that LootTableLoadEvent has been posted for.
     */
    public LootTable legacyBridgeAdditions(legacybridge.v1122.net.minecraft.util.ResourceLocation id) {
        var known = additions.get(id);
        return known != null ? known : loaded(additions, id, standIn(id));
    }
    /** A vanilla chest is rolled by the game; what is here stands in for it, so mods can add to it (Mystcraft adds to its "main" pool). */
    private static LootTable standIn(legacybridge.v1122.net.minecraft.util.ResourceLocation id) {
        var empty = new LootTable();
        // shortcut: that pool is nothing, at weight 100 over two rolls, so an added entry comes about as often as beside vanilla's own, not exactly
        if (id.func_110624_b().equals("minecraft") && id.func_110623_a().startsWith("chests/"))
            empty.addPool(new LootPool(new LootEntry[] {new LootEntry(100, 0, null, "vanilla") {
                @Override public void legacyBridgeAdd(java.util.List<legacybridge.v1122.net.minecraft.item.ItemStack> out, java.util.Random rand, boolean byPlayer, int looting) {}
            }}, null, new RandomValueRange(2F), null, "main"));
        return empty;
    }
    private LootTable loaded(java.util.Map<legacybridge.v1122.net.minecraft.util.ResourceLocation, LootTable> into, legacybridge.v1122.net.minecraft.util.ResourceLocation id, LootTable table) {
        var first = into.putIfAbsent(id, table);
        if (first != null) return first;
        try { // 1.12.2 posted this for every table it loaded: mods add their pools here
            legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new legacybridge.v1122.net.minecraftforge.event.LootTableLoadEvent(id, table, this));
        } catch (RuntimeException | LinkageError e) {
            org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("a mod failed on loading loot table {}", id, e);
        }
        return table;
    }
}
