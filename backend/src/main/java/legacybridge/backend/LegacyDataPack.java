package legacybridge.backend;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.BlockItem;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Server data for bridged legacy blocks (D15): a generated data pack with one loot table per bridged
 * block, so it drops its own item in the variant (legacy metadata 0-15) it was placed as.
 */
// shortcut: every bridged block drops itself (no 1.12.2 getDrops yet: ores don't drop their ore item, machines drop variant 0); forward legacy drops with K14.
final class LegacyDataPack {
    private LegacyDataPack() {}

    static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) return;
        event.addRepositorySource(LegacyDataPack::addPack);
    }

    /** The recipes the pack was made from. Everything else in it is fixed once the mods have loaded; recipes can still change (UniDict), so /reload makes the pack again then. */
    private static List<Object> madeFrom;

    private static List<Object> recipeState() {
        var out = new java.util.ArrayList<Object>();
        for (Object r : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValues()) out.add(r);
        legacybridge.v1122.net.minecraft.item.crafting.FurnaceRecipes.func_77602_a().func_77599_b().forEach((in, made) -> { out.add(ingredient((legacybridge.v1122.net.minecraft.item.ItemStack) in)); out.add(result((legacybridge.v1122.net.minecraft.item.ItemStack) made)); });
        return out;
    }

    private static synchronized void addPack(Consumer<Pack> out) {
        Path dir = FMLPaths.GAMEDIR.get().resolve("legacybridge").resolve("generated-data");
        try {
            var now = recipeState();
            if (!now.equals(madeFrom) || !java.nio.file.Files.isDirectory(dir)) {
                madeFrom = null; // a failed attempt is made again
                generate(dir);
                madeFrom = now;
            }
        } catch (IOException e) {
            LegacyBridgeMod.LOG.error("couldn't write legacy loot tables to {}", dir, e);
            return;
        }
        // a known pack, as NeoForge's mod packs: without it the biomes count as experimental and every singleplayer world asks for a backup first.
        // Its version is the biomes' content: a client whose mod settings made other biomes is sent the server's.
        var known = new net.minecraft.server.packs.repository.KnownPack("legacybridge", "generated-data", LegacyBiomeData.version);
        out.accept(new Pack(new PackLocationInfo("legacybridge/generated-data", Component.literal("Legacy Mods Compat (generated data)"), PackSource.BUILT_IN, Optional.of(known)),
                new PathPackResources.PathResourcesSupplier(dir),
                new Pack.Metadata(Component.literal("Legacy Mods Compat"), PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of(), true),
                new PackSelectionConfig(true, Pack.Position.TOP, false)));
    }

    static void generate(Path dir) throws IOException {
        LegacyClientAssets.clear(dir);
        LegacyRecords.write(dir);
        int tables = 0;
        for (LegacyRegistration.Bridged b : LegacyRegistration.bridgedItems()) {
            if (!(b.modern() instanceof BlockItem bi)) continue;
            var blockId = BuiltInRegistries.BLOCK.getKey(bi.getBlock());
            JsonArray modifiers = new JsonArray();
            for (LegacyContent.Variant v : LegacyContent.variants(b.legacy(), b.id().getNamespace(), b.id().getPath())) {
                if (v.meta() == 0 || !(bi.getBlock() instanceof LegacyBridgeBlock lb) || v.meta() > lb.maxMeta()) continue; // 0 is the plain stack
                JsonObject state = new JsonObject();
                state.addProperty("meta", Integer.toString(v.meta()));
                JsonObject cond = new JsonObject();
                cond.addProperty("type", "minecraft:match_block");
                cond.addProperty("blocks", blockId.toString());
                cond.add("state", state);
                JsonObject strings = new JsonObject();
                JsonArray values = new JsonArray();
                values.add(Integer.toString(v.meta()));
                strings.add("values", values);
                strings.addProperty("mode", "replace_all");
                JsonObject m = new JsonObject();
                m.addProperty("type", "minecraft:set_custom_model_data");
                m.add("condition", cond);
                m.add("strings", strings);
                modifiers.add(m);
            }
            JsonObject entry = new JsonObject();
            entry.addProperty("type", "minecraft:item");
            entry.addProperty("name", b.id().toString());
            if (!modifiers.isEmpty()) entry.add("modifier", modifiers);
            JsonArray entries = new JsonArray();
            entries.add(entry);
            JsonObject survives = new JsonObject();
            survives.addProperty("type", "minecraft:survives_explosion");
            JsonObject pool = new JsonObject();
            pool.add("condition", survives);
            pool.add("entries", entries);
            pool.addProperty("rolls", 1);
            JsonArray pools = new JsonArray();
            pools.add(pool);
            JsonObject table = new JsonObject();
            table.addProperty("type", "minecraft:block");
            table.add("pools", pools);
            LegacyClientAssets.write(dir.resolve("data/" + blockId.getNamespace() + "/loot_table/blocks/" + blockId.getPath() + ".json"), table);
            tables++;
        }
        LegacyBridgeMod.LOG.info("legacy loot tables: {} in {}", tables, dir);
        recipes(dir);
        chestLoot(dir);
        LegacyAdvancements.generate(dir);
        miningTags(dir);
        motionTags(dir);
        LegacyBiomeData.write(dir);
    }

    /**
     * Mods' additions to vanilla chest loot (1.12.2: IC2's Ic2Loot adds the pool of its own assets/ic2/loot_tables/chests/X.json to
     * minecraft:chests/X on LootTableLoadEvent). Each such file becomes a modern chest table of its own plus a global loot modifier
     * (neoforge:add_table) that adds it to the vanilla table.
     * shortcut: item entries with set_count/set_data only (every 1.12.2 table IC2 ships); conditions, nested tables and other
     * functions are skipped with a warning; add them when a mod's file needs them.
     */
    static void chestLoot(Path dir) throws IOException {
        int tables = 0;
        for (var e : new java.util.ArrayList<>(LegacyContent.jarEntries().values())) for (String entry : e) {
            var m = java.util.regex.Pattern.compile("assets/([a-z0-9_.-]+)/loot_tables/(chests/[a-z0-9_/.-]+)\\.json").matcher(entry);
            if (!m.matches()) continue;
            String ns = m.group(1), path = m.group(2), name = ns + "_" + path.substring("chests/".length()).replace('/', '_');
            JsonObject table = new JsonObject();
            table.addProperty("type", "minecraft:chest");
            JsonArray pools = new JsonArray();
            try { // one odd table must not stop the server from starting
                JsonObject legacy = com.google.gson.JsonParser.parseString(LegacyContent.jarText(entry)).getAsJsonObject();
                for (JsonElement pe : legacy.getAsJsonArray("pools")) pools.add(chestPool(pe.getAsJsonObject(), entry));
            } catch (RuntimeException ex) { LegacyBridgeMod.LOG.warn("chest loot {} skipped: {}", entry, ex.toString()); continue; }
            table.add("pools", pools);
            LegacyClientAssets.write(dir.resolve("data/legacybridge/loot_table/chests/" + name + ".json"), table);
            JsonObject cond = new JsonObject();
            cond.addProperty("type", "neoforge:loot_table_id");
            cond.addProperty("loot_table_id", "minecraft:" + path);
            JsonObject glm = new JsonObject();
            glm.addProperty("type", "neoforge:add_table");
            glm.add("condition", cond);
            glm.addProperty("table", "legacybridge:chests/" + name);
            LegacyClientAssets.write(dir.resolve("data/legacybridge/loot_modifiers/" + name + ".json"), glm);
            tables++;
        }
        if (tables == 0) return;
        // NeoForge 26.3 loads every file in loot_modifiers/ itself: no global_loot_modifiers.json list (it failed to parse as a modifier)
        LegacyBridgeMod.LOG.info("legacy chest loot: {} mod tables added to vanilla chests", tables);
    }

    private static JsonObject range(JsonElement legacy) {
        JsonObject r = new JsonObject();
        if (legacy.isJsonObject()) {
            r.addProperty("type", "minecraft:uniform");
            r.add("min", legacy.getAsJsonObject().get("min"));
            r.add("max", legacy.getAsJsonObject().get("max"));
        } else { r.addProperty("type", "minecraft:constant"); r.add("value", legacy); }
        return r;
    }

    static JsonObject chestPool(JsonObject legacy, String file) {
        JsonObject pool = new JsonObject();
        pool.add("rolls", range(legacy.get("rolls")));
        JsonArray entries = new JsonArray();
        for (JsonElement ee : legacy.getAsJsonArray("entries")) {
            JsonObject le = ee.getAsJsonObject(), entry = new JsonObject();
            String type = le.get("type").getAsString();
            if (type.equals("empty")) entry.addProperty("type", "minecraft:empty");
            else if (type.equals("item") && BuiltInRegistries.ITEM.containsKey(net.minecraft.resources.Identifier.parse(le.get("name").getAsString()))) {
                entry.addProperty("type", "minecraft:item");
                entry.addProperty("name", le.get("name").getAsString());
                JsonArray modifiers = new JsonArray();
                if (le.has("functions")) for (JsonElement fe : le.getAsJsonArray("functions")) {
                    JsonObject lf = fe.getAsJsonObject(), f = new JsonObject();
                    switch (lf.get("function").getAsString()) {
                        case "set_count" -> { f.addProperty("type", "minecraft:set_count"); f.add("count", range(lf.get("count"))); }
                        case "set_data" -> { // metadata: the bridge keeps it in custom model data string 0
                            JsonArray values = new JsonArray();
                            JsonElement data = lf.get("data"); // a number, or {min, max}: the bridge keeps one value, the min
                            values.add((data.isJsonObject() ? data.getAsJsonObject().get("min") : data).getAsString());
                            JsonObject strings = new JsonObject();
                            strings.add("values", values);
                            strings.addProperty("mode", "replace_all");
                            f.addProperty("type", "minecraft:set_custom_model_data");
                            f.add("strings", strings);
                        }
                        default -> { LegacyBridgeMod.LOG.warn("chest loot {}: function {} skipped", file, lf.get("function")); continue; }
                    }
                    modifiers.add(f);
                }
                if (!modifiers.isEmpty()) entry.add("modifier", modifiers);
            } else { LegacyBridgeMod.LOG.warn("chest loot {}: entry {} skipped", file, le); continue; }
            if (le.has("weight")) entry.add("weight", le.get("weight"));
            entries.add(entry);
        }
        pool.add("entries", entries);
        return pool;
    }

    /**
     * Legacy recipes (D19): one legacybridge:legacy_crafting recipe per legacy IRecipe (the legacy code matches
     * and crafts), and a smelting recipe per legacy furnace recipe that makes or uses a bridged item.
     */
    static void recipes(Path dir) throws IOException {
        int crafting = 0, smelting = 0, skipped = 0;
        for (Object k : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getKeys()) {
            String id = k.toString();
            JsonObject r = new JsonObject();
            r.addProperty("type", "legacybridge:legacy_crafting");
            r.addProperty("legacy", id);
            LegacyClientAssets.write(dir.resolve("data/legacybridge/recipe/crafting/" + safe(id) + ".json"), r);
            crafting++;
        }
        var furnace = legacybridge.v1122.net.minecraft.item.crafting.FurnaceRecipes.func_77602_a();
        for (var e : ((java.util.Map<legacybridge.v1122.net.minecraft.item.ItemStack, legacybridge.v1122.net.minecraft.item.ItemStack>) furnace.func_77599_b()).entrySet()) {
            JsonElement in = ingredient(e.getKey());
            JsonObject out = result(e.getValue());
            if (in == null || out == null) { skipped++; continue; }
            if (isVanilla(e.getKey()) && isVanilla(e.getValue())) continue; // modern Minecraft has its own
            JsonObject r = new JsonObject();
            r.addProperty("type", "minecraft:smelting");
            r.add("ingredient", in);
            r.add("result", out);
            r.addProperty("experience", furnace.func_151398_b(e.getValue()));
            r.addProperty("cookingtime", 200);
            LegacyClientAssets.write(dir.resolve("data/legacybridge/recipe/smelting/" + smelting + ".json"), r);
            smelting++;
        }
        LegacyBridgeMod.LOG.info("legacy recipes: {} crafting, {} smelting ({} not representable)", crafting, smelting, skipped);
    }

    private static String safe(String id) { return id.toLowerCase(java.util.Locale.ROOT).replace(':', '/').replaceAll("[^a-z0-9/._-]", "_"); }

    private static boolean isVanilla(legacybridge.v1122.net.minecraft.item.ItemStack s) {
        Object key = legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getKey(s.func_77973_b());
        return key != null && key.toString().startsWith("minecraft:");
    }

    /** A stack's modern item id, its variant (-1: none) and whether it means any variant; null if it has no modern form. Ids only: item stacks can't be made this early. */
    private static Object[] modern(legacybridge.v1122.net.minecraft.item.ItemStack s, boolean wildcardOk) {
        if (s == null || s.func_190926_b()) return null;
        int meta = s.func_77952_i();
        var bridgedItem = LegacyRegistration.modernItem(s.func_77973_b());
        String id;
        if (bridgedItem != null) id = BuiltInRegistries.ITEM.getKey(bridgedItem).toString();
        else {
            Object key = legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getKey(s.func_77973_b());
            if (key == null) return null;
            if (meta == 32767 && !wildcardOk) return null;
            id = LegacyFlattening.modernId(key.toString(), meta == 32767 ? 0 : meta);
            if (id == null) return null;
        }
        return new Object[]{id, bridgedItem != null && meta != 0 && meta != 32767 ? meta : -1, meta == 32767, bridgedItem != null};
    }

    private static JsonElement ingredient(legacybridge.v1122.net.minecraft.item.ItemStack s) {
        Object[] m = modern(s, true);
        if (m == null) return null;
        if ((Boolean) m[2] && !(Boolean) m[3]) return anyVariant(s);
        if ((Boolean) m[2] || !(Boolean) m[3]) return new com.google.gson.JsonPrimitive((String) m[0]); // any variant, or a vanilla item
        if ((Integer) m[1] < 0) {
            // variant 0 has no custom model data: the item minus its other variants. (A strict empty-components ingredient never
            // matches: NeoForge's exhaustive test also counts the item's default components.)
            var legacy = s.func_77973_b();
            var key = legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getKey(legacy).toString().split(":", 2);
            JsonElement result = new com.google.gson.JsonPrimitive((String) m[0]);
            for (LegacyContent.Variant v : LegacyContent.variants(legacy, key[0], key[1])) {
                if (v.meta() == 0) continue;
                JsonObject o = new JsonObject();
                o.addProperty("neoforge:ingredient_type", "neoforge:components");
                o.addProperty("items", (String) m[0]);
                o.add("components", cmd(v.meta()));
                o.addProperty("strict", false);
                JsonObject d = new JsonObject(); // nested: the difference ingredient takes one ingredient to subtract, not a list
                d.addProperty("neoforge:ingredient_type", "neoforge:difference");
                d.add("base", result);
                d.add("subtracted", o);
                result = d;
            }
            return result;
        }
        // one variant of a bridged item: its custom model data, exactly
        JsonObject i = new JsonObject();
        i.addProperty("neoforge:ingredient_type", "neoforge:components");
        i.addProperty("items", (String) m[0]);
        i.add("components", cmd((Integer) m[1]));
        i.addProperty("strict", false);
        return i;
    }

    /** A vanilla ingredient with any metadata: every item those metadata values became (1.12.2 planks: all six woods). */
    static JsonElement anyVariant(legacybridge.v1122.net.minecraft.item.ItemStack s) {
        String key = String.valueOf(legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getKey(s.func_77973_b()));
        var ids = new java.util.LinkedHashSet<String>();
        for (int meta = 0; meta < (s.func_77973_b().func_77614_k() ? 16 : 1); meta++) { // getHasSubtypes: without it metadata is wear
            String id = LegacyFlattening.modernId(key, meta);
            if (id != null) ids.add(id);
        }
        var list = new JsonArray();
        ids.forEach(list::add);
        return list.size() == 1 ? list.get(0) : list;
    }

    static JsonObject result(legacybridge.v1122.net.minecraft.item.ItemStack s) {
        Object[] m = modern(s, false);
        if (m == null) return null;
        JsonObject r = new JsonObject();
        r.addProperty("id", (String) m[0]);
        r.addProperty("count", s.func_190916_E());
        if ((Integer) m[1] >= 0) r.add("components", cmd((Integer) m[1]));
        return r;
    }

    private static JsonObject cmd(int meta) {
        JsonObject c = new JsonObject();
        if (meta >= 0) {
            JsonObject d = new JsonObject();
            JsonArray strings = new JsonArray();
            strings.add(Integer.toString(meta));
            d.add("strings", strings);
            c.add("minecraft:custom_model_data", d);
        }
        return c;
    }

    /** No harvest tool set: the tool vanilla 1.12.2 found effective for the material (pickaxe on stone and metal, ...). */
    private static String toolForMaterial(legacybridge.v1122.net.minecraft.block.material.Material m) {
        if (m == legacybridge.v1122.net.minecraft.block.material.Material.field_151576_e || m == legacybridge.v1122.net.minecraft.block.material.Material.field_151573_f
                || m == legacybridge.v1122.net.minecraft.block.material.Material.field_151574_g) return "pickaxe";
        if (m == legacybridge.v1122.net.minecraft.block.material.Material.field_151575_d) return "axe";
        if (m == legacybridge.v1122.net.minecraft.block.material.Material.field_151578_c || m == legacybridge.v1122.net.minecraft.block.material.Material.field_151577_b
                || m == legacybridge.v1122.net.minecraft.block.material.Material.field_151595_p) return "shovel";
        return null;
    }

    /**
     * Mining speed: a bridged block joins minecraft:mineable/<tool> for each tool its 1.12.2 harvest tool says
     * (any of its variants). shortcut: no needs_*_tool tiers (blocks drop for any tool, as before); add them
     * with requiresCorrectToolForDrops if harvest levels should matter.
     */
    static void miningTags(Path dir) throws IOException {
        java.util.Map<String, JsonArray> tags = new java.util.TreeMap<>();
        for (var e : LegacyRegistration.blocks().entrySet()) {
            if (!(e.getValue() instanceof LegacyBridgeBlock b)) continue;
            java.util.Set<String> tools = new java.util.TreeSet<>();
            for (int meta = 0; meta <= Math.min(b.maxMeta(), 15); meta++) {
                try {
                    var st = b.legacy().func_176203_a(meta);
                    String tool = b.legacy().getHarvestTool(st);
                    if (tool == null) tool = toolForMaterial(b.legacy().func_149688_o(st));
                    if (tool != null) tools.add(tool);
                } catch (RuntimeException ignored) { } // not every metadata is a state
            }
            for (String tool : tools) {
                String tag = switch (tool) { case "pickaxe" -> "pickaxe"; case "axe" -> "axe"; case "shovel" -> "shovel"; default -> null; };
                if (tag != null) tags.computeIfAbsent(tag, t -> new JsonArray()).add(BuiltInRegistries.BLOCK.getKey(b).toString());
            }
        }
        for (var t : tags.entrySet()) {
            JsonObject tag = new JsonObject();
            tag.addProperty("replace", false);
            tag.add("values", t.getValue());
            LegacyClientAssets.write(dir.resolve("data/minecraft/tags/block/mineable/" + t.getKey() + ".json"), tag);
        }
        LegacyBridgeMod.LOG.info("legacy mining tags: {}", tags);
    }

    /**
     * 26.3's height maps (MOTION_BLOCKING*: natural spawning, rain, mob AI) ask a block tag, not the block: a 1.12 block whose material
     * blocks movement goes in blocks_motion_no_leaves, a leaves one in blocks_motion (so MOTION_BLOCKING_NO_LEAVES skips it, as vanilla).
     */
    static void motionTags(Path dir) throws IOException {
        JsonArray solid = new JsonArray(), leaves = new JsonArray();
        for (var e : LegacyRegistration.blocks().entrySet()) {
            if (!(e.getValue() instanceof LegacyBridgeBlock b)) continue;
            try {
                var m = b.legacy().func_149688_o(b.legacy().func_176223_P());
                if (!m.func_76230_c()) continue;
                (m == legacybridge.v1122.net.minecraft.block.material.Material.field_151584_j ? leaves : solid).add(BuiltInRegistries.BLOCK.getKey(b).toString());
            } catch (RuntimeException ignored) { } // no material: left out, as air
        }
        for (var t : java.util.Map.of("blocks_motion_no_leaves", solid, "blocks_motion", leaves).entrySet()) {
            JsonObject tag = new JsonObject();
            tag.addProperty("replace", false);
            tag.add("values", t.getValue());
            LegacyClientAssets.write(dir.resolve("data/minecraft/tags/block/" + t.getKey() + ".json"), tag);
        }
        LegacyBridgeMod.LOG.info("legacy motion tags: {} solid, {} leaves", solid.size(), leaves.size());
    }
}
