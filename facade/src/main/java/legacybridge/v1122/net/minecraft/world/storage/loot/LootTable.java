// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: loot tables).
package legacybridge.v1122.net.minecraft.world.storage.loot;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LootTable {
    public static legacybridge.v1122.net.minecraft.world.storage.loot.LootTable field_186464_a = new LootTable();
    private final java.util.List<LootPool> pools = new java.util.ArrayList<>();
    public LootTable() {}
    public legacybridge.v1122.net.minecraft.world.storage.loot.LootPool getPool(String name) { for (var p : pools) if (name != null && name.equals(p.legacyBridgeName())) return p; return null; }
    public void addPool(legacybridge.v1122.net.minecraft.world.storage.loot.LootPool pool) { pools.add(pool); }
    /** generateLootForPools, without a LootContext: what a mob that died drops */
    public java.util.List<legacybridge.v1122.net.minecraft.item.ItemStack> legacyBridgeGenerate(java.util.Random rand, boolean byPlayer, int looting) {
        var out = new java.util.ArrayList<legacybridge.v1122.net.minecraft.item.ItemStack>();
        for (var p : pools) p.legacyBridgeGenerate(out, rand, byPlayer, looting);
        return out;
    }

    /** A 1.12.2 loot table JSON (pools of item entries; functions set_count, set_data, looting_enchant; conditions killed_by_player, random_chance, random_chance_with_looting). shortcut: other entry types and functions are skipped; add them when a mod's table needs them */
    public static LootTable legacyBridgeParse(com.google.gson.JsonObject json, LootTableManager tables) {
        var table = new LootTable();
        if (!json.has("pools")) return table;
        for (var pe : json.getAsJsonArray("pools")) {
            var pj = pe.getAsJsonObject();
            var entries = new java.util.ArrayList<LootEntry>();
            for (var ee : pj.getAsJsonArray("entries")) {
                var ej = ee.getAsJsonObject();
                String type = ej.has("type") ? ej.get("type").getAsString() : "item";
                if (type.equals("loot_table")) { // another table rolled in place
                    var other = new legacybridge.v1122.net.minecraft.util.ResourceLocation(ej.get("name").getAsString());
                    entries.add(new LootEntry(ej.has("weight") ? ej.get("weight").getAsInt() : 1, ej.has("quality") ? ej.get("quality").getAsInt() : 0, conditions(ej), ej.has("entryName") ? ej.get("entryName").getAsString() : other.toString()) {
                        @Override public void legacyBridgeAdd(java.util.List<legacybridge.v1122.net.minecraft.item.ItemStack> out, java.util.Random rand, boolean byPlayer, int looting) {
                            out.addAll(tables.func_186521_a(other).legacyBridgeGenerate(rand, byPlayer, looting));
                        }
                    });
                    continue;
                }
                if (type.equals("empty")) { // a weight that gives nothing: without it the others come far too often
                    entries.add(new LootEntry(ej.has("weight") ? ej.get("weight").getAsInt() : 1, ej.has("quality") ? ej.get("quality").getAsInt() : 0, conditions(ej), ej.has("entryName") ? ej.get("entryName").getAsString() : "empty") {
                        @Override public void legacyBridgeAdd(java.util.List<legacybridge.v1122.net.minecraft.item.ItemStack> out, java.util.Random rand, boolean byPlayer, int looting) {}
                    });
                    continue;
                }
                if (!type.equals("item")) continue;
                var item = legacybridge.v1122.net.minecraft.item.Item.func_111206_d(ej.get("name").getAsString());
                if (item == null) continue;
                var fns = new java.util.ArrayList<legacybridge.v1122.net.minecraft.world.storage.loot.functions.LootFunction>();
                if (ej.has("functions")) for (var fe : ej.getAsJsonArray("functions")) {
                    var fj = fe.getAsJsonObject();
                    String f = fj.get("function").getAsString().replace("minecraft:", "");
                    var conds = conditions(fj);
                    if (f.equals("set_count")) fns.add(new legacybridge.v1122.net.minecraft.world.storage.loot.functions.SetCount(conds, range(fj.get("count")), false));
                    else if (f.equals("looting_enchant")) fns.add(new legacybridge.v1122.net.minecraft.world.storage.loot.functions.SetCount(conds, range(fj.get("count")), true));
                    else if (f.equals("set_data")) fns.add(new legacybridge.v1122.net.minecraft.world.storage.loot.functions.SetMetadata(conds, range(fj.get("data"))));
                    else if (f.equals("furnace_smelt")) fns.add(smelt(conds));
                    else {
                        var own = legacybridge.v1122.net.minecraft.world.storage.loot.functions.LootFunctionManager.legacyBridgeSerializer(fj.get("function").getAsString());
                        if (own != null) fns.add(own.func_186530_b(fj, null, conds));
                    }
                }
                entries.add(new LootEntryItem(item, ej.has("weight") ? ej.get("weight").getAsInt() : 1, ej.has("quality") ? ej.get("quality").getAsInt() : 0,
                        fns.toArray(new legacybridge.v1122.net.minecraft.world.storage.loot.functions.LootFunction[0]), conditions(ej), ej.has("name") ? ej.get("name").getAsString() : null));
            }
            table.addPool(new LootPool(entries.toArray(new LootEntry[0]), conditions(pj), pj.has("rolls") ? range(pj.get("rolls")) : null, pj.has("bonus_rolls") ? range(pj.get("bonus_rolls")) : null, pj.has("name") ? pj.get("name").getAsString() : null));
        }
        return table;
    }

    /** Is the mob being looted on fire (set by its dropLoot). */
    public static final ThreadLocal<Boolean> ON_FIRE = ThreadLocal.withInitial(() -> false);

    /** furnace_smelt: what the furnace would make of it, as many */
    private static legacybridge.v1122.net.minecraft.world.storage.loot.functions.LootFunction smelt(legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition[] conditions) {
        return new legacybridge.v1122.net.minecraft.world.storage.loot.functions.LootFunction(conditions) {
            @Override protected legacybridge.v1122.net.minecraft.item.ItemStack run(legacybridge.v1122.net.minecraft.item.ItemStack stack, java.util.Random rand, int looting) {
                var result = legacybridge.v1122.net.minecraft.item.crafting.FurnaceRecipes.func_77602_a().func_151395_a(stack);
                if (result.func_190926_b()) return stack;
                var smelted = result.func_77946_l();
                smelted.func_190920_e(stack.func_190916_E());
                return smelted;
            }
        };
    }

    private static RandomValueRange range(com.google.gson.JsonElement e) {
        if (e.isJsonObject()) return new RandomValueRange(e.getAsJsonObject().get("min").getAsFloat(), e.getAsJsonObject().get("max").getAsFloat());
        return new RandomValueRange(e.getAsFloat());
    }

    private static legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition[] conditions(com.google.gson.JsonObject j) {
        var out = new java.util.ArrayList<legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition>();
        if (j.has("conditions")) for (var ce : j.getAsJsonArray("conditions")) {
            var cj = ce.getAsJsonObject();
            switch (cj.get("condition").getAsString().replace("minecraft:", "")) {
                case "killed_by_player" -> out.add(new legacybridge.v1122.net.minecraft.world.storage.loot.conditions.KilledByPlayer(cj.has("inverse") && cj.get("inverse").getAsBoolean()));
                case "random_chance" -> out.add(new legacybridge.v1122.net.minecraft.world.storage.loot.conditions.RandomChance(cj.get("chance").getAsFloat()));
                case "random_chance_with_looting" -> out.add(new legacybridge.v1122.net.minecraft.world.storage.loot.conditions.RandomChanceWithLooting(cj.get("chance").getAsFloat(), cj.get("looting_multiplier").getAsFloat()));
                case "entity_properties" -> { // the looted mob burning, the one property 1.12.2 had
                    var properties = cj.getAsJsonObject("properties");
                    if (cj.get("entity").getAsString().equals("this") && properties.has("on_fire")) {
                        boolean wanted = properties.get("on_fire").getAsBoolean();
                        out.add(new legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition() {
                            @Override public boolean legacyBridgeTest(java.util.Random rand, boolean byPlayer, int looting) { return ON_FIRE.get() == wanted; }
                        });
                    }
                }
                default -> {
                    var own = legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootConditionManager.legacyBridgeSerializer(cj.get("condition").getAsString());
                    if (own != null) out.add(own.func_186603_b(cj, null));
                }
            }
        }
        return out.toArray(new legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition[0]);
    }
    // ---- added by tools/stubgen --merge
    /** fillInventory: the loot, big stacks split, into random empty slots */
    public void func_186460_a(legacybridge.v1122.net.minecraft.inventory.IInventory p0, java.util.Random p1, legacybridge.v1122.net.minecraft.world.storage.loot.LootContext p2) {
        var loot = legacyBridgeGenerate(p1, false, 0);
        var free = new java.util.ArrayList<Integer>();
        for (int i = 0; i < p0.func_70302_i_(); i++) if (p0.func_70301_a(i).func_190926_b()) free.add(i);
        java.util.Collections.shuffle(free, p1);
        var split = new java.util.ArrayList<legacybridge.v1122.net.minecraft.item.ItemStack>();
        while (loot.size() + split.size() < free.size()) {
            var big = loot.stream().filter(s -> s.func_190916_E() > 1).findFirst().orElse(null);
            if (big == null) break;
            loot.remove(big);
            var half = big.func_77979_a(1 + p1.nextInt(big.func_190916_E() / 2));
            for (var s : new legacybridge.v1122.net.minecraft.item.ItemStack[] {big, half}) (s.func_190916_E() > 1 && p1.nextBoolean() ? loot : split).add(s);
        }
        loot.addAll(split);
        for (var s : loot) {
            if (free.isEmpty()) return;
            p0.func_70299_a(free.remove(free.size() - 1), s);
        }
    }
    // ---- added by tools/stubgen --merge
    /** generateLootForPools */
    public java.util.List func_186462_a(java.util.Random p0, legacybridge.v1122.net.minecraft.world.storage.loot.LootContext p1) { return legacyBridgeGenerate(p0, false, 0); }
}
