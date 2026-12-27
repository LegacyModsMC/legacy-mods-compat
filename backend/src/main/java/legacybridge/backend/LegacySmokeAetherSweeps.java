package legacybridge.backend;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import legacybridge.v1122.net.minecraft.inventory.IInventory;

/** The Aether's whole recipe list: every crafting recipe its jar declares, and every altar and freezer recipe it registers. */
final class LegacySmokeAetherSweeps {
    private LegacySmokeAetherSweeps() {}

    private static legacybridge.v1122.net.minecraft.item.ItemStack legacy(String name, int data, int count) {
        var item = legacybridge.v1122.net.minecraft.item.Item.func_111206_d(name);
        return item == null ? null : new legacybridge.v1122.net.minecraft.item.ItemStack(item, count, data);
    }

    /** One ingredient of a recipe file as a stack of today's game. */
    private static ItemStack ingredient(JsonElement e) {
        if (e.isJsonArray()) return ingredient(e.getAsJsonArray().get(0));
        JsonObject o = e.getAsJsonObject();
        legacybridge.v1122.net.minecraft.item.ItemStack stack;
        if (o.has("ore")) {
            var ores = legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.getOres(o.get("ore").getAsString());
            stack = ores.isEmpty() ? null : (legacybridge.v1122.net.minecraft.item.ItemStack) ores.get(0);
        } else {
            int data = o.has("data") ? o.get("data").getAsInt() : 0;
            stack = legacy(o.get("item").getAsString(), data == 32767 ? 0 : data, 1);
        }
        return stack == null ? ItemStack.EMPTY : LegacyStacks.toModern(stack).copyWithCount(1);
    }

    private static String show(ItemStack s) {
        if (s.isEmpty()) return "nothing";
        return BuiltInRegistries.ITEM.getKey(s.getItem()) + "@" + LegacyStacks.toLegacy(s).func_77960_j() + "x" + s.getCount();
    }

    /** Wrong recipes, each as "file: got X for Y". */
    static List<String> crafting(java.util.function.BiFunction<int[], ItemStack[], ItemStack> craft, int[] count) {
        var wrong = new ArrayList<String>();
        var entries = LegacyContent.jarEntries().values().stream().flatMap(java.util.Set::stream).filter(n -> n.startsWith("assets/aether_legacy/recipes/") && n.endsWith(".json") && !n.contains("/_")).sorted().toList();
        for (var entry : entries) {
            String file = entry.substring(entry.lastIndexOf('/') + 1, entry.length() - 5);
            try {
                var json = JsonParser.parseString(LegacyContent.jarText(entry)).getAsJsonObject();
                var result = json.getAsJsonObject("result");
                var expected = legacy(result.get("item").getAsString(), result.has("data") ? result.get("data").getAsInt() : 0, result.has("count") ? result.get("count").getAsInt() : 1);
                if (expected == null) { wrong.add(file + ": no item " + result.get("item")); continue; }
                var want = LegacyStacks.toModern(expected);
                int w, h;
                ItemStack[] grid;
                if (json.has("pattern")) {
                    var pattern = json.getAsJsonArray("pattern");
                    var key = json.getAsJsonObject("key");
                    h = pattern.size();
                    w = pattern.get(0).getAsString().length();
                    grid = new ItemStack[w * h];
                    for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                        String c = pattern.get(y).getAsString().substring(x, x + 1);
                        grid[y * w + x] = c.equals(" ") ? ItemStack.EMPTY : ingredient(key.get(c));
                    }
                } else {
                    var list = json.getAsJsonArray("ingredients");
                    w = Math.min(3, list.size());
                    h = (list.size() + w - 1) / w;
                    grid = new ItemStack[w * h];
                    java.util.Arrays.fill(grid, ItemStack.EMPTY);
                    for (int i = 0; i < list.size(); i++) grid[i] = ingredient(list.get(i));
                }
                var got = craft.apply(new int[] {w, h}, grid);
                count[0]++;
                if (!show(got).equals(show(want))) wrong.add(file + ": " + show(got) + " for " + show(want));
            } catch (RuntimeException e) {
                wrong.add(file + ": " + e);
            }
        }
        return wrong;
    }

    /** Every altar and freezer recipe, each run through a real machine's own update with its progress moved to the last tick. */
    static List<String> machines(ServerLevel level, BlockPos altarAt, BlockPos freezerAt, int[] count) {
        var wrong = new ArrayList<String>();
        var all = new LinkedHashMap<String, List<Object>>();
        for (var registry : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.inEventOrder())
            for (Object value : registry.getValuesCollection()) {
                String type = value.getClass().getSimpleName();
                if (type.equals("AetherEnchantment") || type.equals("AetherFreezable")) all.computeIfAbsent(type, k -> new ArrayList<>()).add(value);
            }
        if (all.size() != 2) wrong.add("recipe registries found: " + all.keySet());
        all.forEach((type, recipes) -> {
            boolean altar = type.equals("AetherEnchantment");
            var at = altar ? altarAt : freezerAt;
            var block = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("aether_legacy", altar ? "enchanter" : "freezer"));
            var fuel = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("aether_legacy", altar ? "ambrosium_shard" : "icestone")), 64);
            level.setBlock(at, block.defaultBlockState(), 3);
            for (Object recipe : recipes) {
                try {
                    var input = ((legacybridge.v1122.net.minecraft.item.ItemStack) recipe.getClass().getMethod("getInput").invoke(recipe)).func_77946_l();
                    var output = (legacybridge.v1122.net.minecraft.item.ItemStack) recipe.getClass().getMethod("getOutput").invoke(recipe);
                    if (input.func_77960_j() == 32767) input.func_77964_b(0);
                    boolean repair = input.func_77973_b() == output.func_77973_b() && input.func_77984_f();
                    if (repair) input.func_77964_b(10);
                    var be = (LegacyBridgeBlockEntity) level.getBlockEntity(at);
                    if (be.legacy() == null) { // placed by setBlock, its tile entity would only come next tick
                        var world = LegacyWorlds.get(level);
                        var placed = (LegacyBridgeBlock) block;
                        world.func_175690_a(new legacybridge.v1122.net.minecraft.util.math.BlockPos(at.getX(), at.getY(), at.getZ()),
                                placed.legacy().createTileEntity(world, placed.legacyState(level.getBlockState(at))));
                        if (be.legacy() == null) { wrong.add(type + ": no tile"); return; }
                    }
                    var inv = (IInventory) be.legacy();
                    for (int i = 0; i < 3; i++) inv.func_70299_a(i, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a);
                    inv.func_70299_a(1, LegacyStacks.toLegacy(fuel.copy()));
                    inv.func_70299_a(0, LegacyStacks.toLegacy(LegacyStacks.toModern(input)));
                    var tick = (legacybridge.v1122.net.minecraft.util.ITickable) inv;
                    tick.func_73660_a();
                    inv.func_174885_b(0, Math.max(0, inv.func_174887_a_(2) - 1));
                    tick.func_73660_a();
                    tick.func_73660_a();
                    var got = LegacyStacks.toModern(inv.func_70301_a(2));
                    var want = LegacyStacks.toModern(output.func_77946_l());
                    count[0]++;
                    boolean same = got.getItem() == want.getItem() && got.getCount() == want.getCount()
                            && (repair ? LegacyStacks.toLegacy(got).func_77952_i() == 0 : LegacyStacks.toLegacy(got).func_77960_j() == LegacyStacks.toLegacy(want).func_77960_j());
                    if (!same) wrong.add(type + " " + show(LegacyStacks.toModern(input)) + ": " + show(got) + " for " + show(want));
                } catch (ReflectiveOperationException | RuntimeException e) {
                    wrong.add(type + ": " + e);
                }
            }
            level.setBlock(at, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        });
        return wrong;
    }
}
