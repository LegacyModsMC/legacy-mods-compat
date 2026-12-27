package legacybridge.backend;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import legacybridge.v1122.net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Mods' 1.12.2 advancements (assets/&lt;ns&gt;/advancements) written into the generated data pack, with the loot they reward. The game's own
 * triggers are translated; a mod's trigger, and killing a mod's mob, become "impossible" here and are granted by the legacy code.
 */
final class LegacyAdvancements {
    private LegacyAdvancements() {}

    private static final Pattern FILE = Pattern.compile("assets/([a-z0-9_.-]+)/advancements/([a-z0-9_/.-]+)\\.json");

    /** A criterion the legacy side grants. */
    private record Watched(Identifier advancement, String criterion, String trigger, JsonObject conditions) {}
    private static final List<Watched> WATCHED = new ArrayList<>();

    static synchronized void generate(Path dir) throws IOException {
        WATCHED.clear();
        int made = 0;
        for (var jar : new ArrayList<>(LegacyContent.jarEntries().values())) for (String entry : jar) {
            var m = FILE.matcher(entry);
            if (!m.matches() || m.group(2).startsWith("recipes/") || m.group(1).equals("minecraft")) continue;
            Identifier id = Identifier.fromNamespaceAndPath(m.group(1), m.group(2));
            try { // one odd file must not stop the server from starting
                var advancement = advancement(id, JsonParser.parseString(LegacyContent.jarText(entry)).getAsJsonObject(), dir);
                LegacyClientAssets.write(dir.resolve("data/" + id.getNamespace() + "/advancement/" + id.getPath() + ".json"), advancement);
                made++;
            } catch (RuntimeException ex) { LegacyBridgeMod.LOG.warn("advancement {} skipped: {}", entry, ex.toString()); }
        }
        if (made > 0) LegacyBridgeMod.LOG.info("legacy advancements: {} ({} criteria granted by the mods)", made, WATCHED.size());
    }

    private static JsonObject advancement(Identifier id, JsonObject legacy, Path dir) throws IOException {
        JsonObject out = new JsonObject();
        if (legacy.has("parent")) out.add("parent", legacy.get("parent"));
        if (legacy.has("requirements")) out.add("requirements", legacy.get("requirements"));
        if (legacy.has("display")) {
            JsonObject display = legacy.getAsJsonObject("display").deepCopy();
            display.add("icon", icon(display.getAsJsonObject("icon")));
            for (String text : new String[] {"title", "description"}) {
                JsonElement t = display.get(text);
                if (t == null || !t.isJsonObject() || !t.getAsJsonObject().has("translate")) continue;
                String english = LegacyContent.englishString(t.getAsJsonObject().get("translate").getAsString());
                if (english != null) t.getAsJsonObject().addProperty("fallback", english);
            }
            // today's background is a texture's name without textures/ and .png
            if (display.has("background")) display.addProperty("background", display.get("background").getAsString().replace(":textures/", ":").replaceAll("\\.png$", ""));
            out.add("display", display);
        }
        JsonObject criteria = new JsonObject();
        for (var c : legacy.getAsJsonObject("criteria").entrySet()) {
            JsonObject in = c.getValue().getAsJsonObject();
            String trigger = in.get("trigger").getAsString();
            if (!trigger.contains(":")) trigger = "minecraft:" + trigger;
            JsonObject conditions = in.has("conditions") ? in.getAsJsonObject("conditions") : new JsonObject();
            JsonObject modern = translate(trigger, conditions);
            if (modern == null) {
                modern = new JsonObject();
                modern.addProperty("trigger", "minecraft:impossible");
                WATCHED.add(new Watched(id, c.getKey(), trigger, conditions));
            }
            criteria.add(c.getKey(), modern);
        }
        out.add("criteria", criteria);
        if (legacy.has("rewards")) {
            out.add("rewards", legacy.get("rewards"));
            var loot = legacy.getAsJsonObject("rewards").getAsJsonArray("loot");
            if (loot != null) for (var table : loot) lootTable(Identifier.parse(table.getAsString()), dir);
        }
        return out;
    }

    private static JsonObject icon(JsonObject legacy) {
        var item = legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(
                new legacybridge.v1122.net.minecraft.util.ResourceLocation(legacy.get("item").getAsString()));
        JsonObject icon = item == null ? null : LegacyDataPack.result(new legacybridge.v1122.net.minecraft.item.ItemStack(
                (legacybridge.v1122.net.minecraft.item.Item) item, 1, legacy.has("data") ? legacy.get("data").getAsInt() : 0));
        if (icon != null) return icon;
        icon = new JsonObject();
        icon.addProperty("id", "minecraft:barrier");
        return icon;
    }

    /** The game's own trigger in today's form; null: the legacy side grants it. */
    private static JsonObject translate(String trigger, JsonObject conditions) {
        JsonObject out = new JsonObject(), c = new JsonObject();
        out.addProperty("trigger", trigger);
        switch (trigger) {
            case "minecraft:changed_dimension" -> {
                for (String side : new String[] {"from", "to"})
                    if (conditions.has(side)) c.addProperty(side, dimension(conditions.get(side).getAsString()));
            }
            case "minecraft:enter_block" -> {
                String block = conditions.get("block").getAsString();
                c.addProperty("block", block);
                if (conditions.has("state")) {
                    int meta = meta(block, conditions.getAsJsonObject("state"));
                    if (meta > 0) {
                        JsonObject state = new JsonObject();
                        state.addProperty("meta", Integer.toString(meta));
                        c.add("state", state);
                    }
                }
            }
            default -> { return null; }
        }
        out.add("conditions", c);
        return out;
    }

    private static String dimension(String name) {
        return switch (name) {
            case "overworld", "the_nether", "the_end" -> "minecraft:" + name;
            default -> "legacybridge:" + name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9/._-]", "_"); // as LegacyDimensions names it
        };
    }

    /** The metadata of the 1.12.2 block state with these property values. */
    private static int meta(String block, JsonObject wanted) {
        var b = (legacybridge.v1122.net.minecraft.block.Block) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(
                new legacybridge.v1122.net.minecraft.util.ResourceLocation(block));
        if (b == null) throw new IllegalArgumentException("unknown block " + block);
        for (int meta = 0; meta < 16; meta++) {
            var state = b.func_176203_a(meta);
            int matched = 0;
            for (Object p : state.func_177228_b().keySet()) {
                var property = (legacybridge.v1122.net.minecraft.block.properties.IProperty) p;
                var value = wanted.get(property.func_177701_a());
                if (value != null && value.getAsString().equals(property.func_177702_a((Comparable) state.func_177229_b(property)))) matched++;
            }
            if (matched == wanted.size()) return meta;
        }
        throw new IllegalArgumentException("no state " + wanted + " of " + block);
    }

    /**
     * A reward's loot table (not a chest's). A mod's own entity_properties on the player are asked once, as the pack is written.
     * shortcut: without the player (the Aether's disable_startup_loot reads only its config); one that needs the player passes.
     */
    private static void lootTable(Identifier id, Path dir) throws IOException {
        String entry = "assets/" + id.getNamespace() + "/loot_tables/" + id.getPath() + ".json", text = LegacyContent.jarText(entry);
        if (text == null) return;
        JsonObject table = new JsonObject();
        table.addProperty("type", "minecraft:advancement_reward");
        JsonArray pools = new JsonArray();
        for (JsonElement pool : JsonParser.parseString(text).getAsJsonObject().getAsJsonArray("pools")) {
            var entries = pool.getAsJsonObject().getAsJsonArray("entries");
            for (var it = entries.iterator(); it.hasNext(); ) if (!allowed(it.next().getAsJsonObject(), entry)) it.remove();
            if (!entries.isEmpty()) pools.add(LegacyDataPack.chestPool(pool.getAsJsonObject(), entry));
        }
        table.add("pools", pools);
        LegacyClientAssets.write(dir.resolve("data/" + id.getNamespace() + "/loot_table/" + id.getPath() + ".json"), table);
    }

    static boolean allowed(JsonObject entry, String file) {
        if (!entry.has("conditions")) return true;
        for (JsonElement ce : entry.getAsJsonArray("conditions")) {
            var c = ce.getAsJsonObject();
            if (!c.get("condition").getAsString().endsWith("entity_properties")) continue;
            for (var p : c.getAsJsonObject("properties").entrySet()) {
                var own = legacybridge.v1122.net.minecraft.world.storage.loot.properties.EntityPropertyManager.legacyBridgeSerializer(p.getKey());
                if (own == null) continue;
                try { if (!own.func_186652_a(p.getValue(), null).func_186657_a(new java.util.Random(), null)) return false; }
                catch (RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.warn("loot {}: property {} not asked: {}", file, p.getKey(), e.toString()); }
            }
        }
        return true;
    }

    /** A player joined: the mods' triggers listen for them. */
    static synchronized void join(ServerPlayer p) {
        var lp = LegacyMenus.player(p);
        var real = lp.legacyBridgeReal;
        for (var w : WATCHED) {
            Runnable grant = () -> {
                var now = real.get() instanceof ServerPlayer sp ? sp : null;
                if (now == null) return;
                var advancement = now.level().getServer().getAdvancements().get(w.advancement());
                if (advancement != null) now.getAdvancements().award(advancement, w.criterion());
            };
            try {
                if (w.trigger().equals("minecraft:player_killed_entity")) CriteriaTriggers.legacyBridgeListenKill(lp, w.conditions(), grant);
                else if (!CriteriaTriggers.legacyBridgeListen(lp, w.trigger(), w.conditions(), grant)) // shortcut: the game's other triggers aren't translated
                    LegacyBridgeMod.LOG.warn("advancement {}: trigger {} isn't bridged", w.advancement(), w.trigger());
            } catch (RuntimeException | LinkageError e) {
                LegacyBridgeMod.LOG.error("advancement {}: trigger {} failed", w.advancement(), w.trigger(), e);
            }
        }
    }
}
