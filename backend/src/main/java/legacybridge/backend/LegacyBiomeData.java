package legacybridge.backend;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.biome.Biome;
import legacybridge.v1122.net.minecraftforge.common.BiomeDictionary;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/**
 * A data-pack biome per biome a mod registered (K25): today's forest file with the mod's climate, colours and vanilla mobs, without
 * the plants (the mod's own decorator grows those, see GameRegistry.generateChunk). Its mod mobs come from LegacySpawner.
 */
final class LegacyBiomeData {
    private LegacyBiomeData() {}

    /** The forest's plant features a 1.12.2 biome decorator does itself. The others keep their order: the game needs one order across all biomes. */
    private static final Set<String> PLANTS = Set.of("minecraft:forest_flowers", "minecraft:trees_birch_and_oak_leaf_litter", "minecraft:patch_bush", "minecraft:flower_default",
            "minecraft:patch_grass_forest", "minecraft:brown_mushroom_normal", "minecraft:red_mushroom_normal");

    /** Changes when any written biome does. */
    static volatile String version = "none";

    static void write(Path dir) throws IOException {
        StringBuilder all = new StringBuilder();
        Map<String, JsonArray> tags = new TreeMap<>();
        int n = 0;
        Set<String> inDimension = LegacyDimensions.dimensionBiomes();
        for (Object o : ForgeRegistries.BIOMES.getValuesCollection()) {
            if (!(o instanceof Biome b) || b instanceof legacybridge.v1122.net.minecraft.world.biome.BridgedBiome || b.legacyBridgeProperties() == null) continue;
            var id = b.getRegistryName();
            try {
                JsonObject j = json(b);
                LegacyClientAssets.write(dir.resolve("data/" + id.func_110624_b() + "/worldgen/biome/" + id.func_110623_a() + ".json"), j);
                all.append(id).append(j);
            } catch (RuntimeException | LinkageError e) {
                LegacyBridgeMod.LOG.error("legacy biome {} could not be turned into a modern one", id, e);
                continue;
            }
            if (!inDimension.contains(id.toString())) tags.computeIfAbsent("minecraft/tags/worldgen/biome/is_overworld", k -> new JsonArray()).add(id.toString()); // a mod dimension's biome (D22) gets no overworld structures
            for (Object t : BiomeDictionary.getTypes(b)) {
                String name = "is_" + ((BiomeDictionary.Type) t).getName().toLowerCase(Locale.ROOT);
                tags.computeIfAbsent("c/tags/worldgen/biome/" + name, k -> new JsonArray()).add(id.toString());
                if (name.equals("is_forest")) tags.computeIfAbsent("minecraft/tags/worldgen/biome/is_forest", k -> new JsonArray()).add(id.toString()); // mineshafts and others go by it
            }
            n++;
        }
        for (var t : tags.entrySet()) {
            JsonObject tag = new JsonObject();
            tag.addProperty("replace", false);
            tag.add("values", t.getValue());
            LegacyClientAssets.write(dir.resolve("data/" + t.getKey() + ".json"), tag);
        }
        all.append(LegacyDimensions.write(dir)); // mod dimensions (D22): their files are part of the pack's version too
        version = java.util.UUID.nameUUIDFromBytes(all.toString().getBytes(StandardCharsets.UTF_8)).toString();
        LegacyBridgeMod.LOG.info("legacy biomes: {} written as data-pack biomes", n);
    }

    static JsonObject json(Biome b) throws IOException {
        JsonObject j;
        try (var in = LegacyBiomeData.class.getClassLoader().getResourceAsStream("data/minecraft/worldgen/biome/forest.json")) {
            if (in == null) throw new IOException("the game's forest biome file is missing");
            j = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
        var props = b.legacyBridgeProperties();
        j.addProperty("temperature", props.temperature);
        j.addProperty("downfall", props.rainfall);
        j.addProperty("has_precipitation", props.enableRain);
        JsonObject effects = j.getAsJsonObject("effects"), attributes = j.getAsJsonObject("attributes");
        if (overrides(b, "func_180627_b", BlockPos.class)) effects.addProperty("grass_color", hex(b.func_180627_b(BlockPos.field_177992_a)));
        if (overrides(b, "func_180625_c", BlockPos.class)) effects.addProperty("foliage_color", hex(b.func_180625_c(BlockPos.field_177992_a)));
        if (overrides(b, "getWaterColorMultiplier")) effects.addProperty("water_color", hex(b.getWaterColorMultiplier()));
        if (overrides(b, "func_76731_a", float.class)) attributes.addProperty("minecraft:visual/sky_color", hex(b.func_76731_a(props.temperature)));
        for (var step : j.getAsJsonArray("features")) {
            var it = step.getAsJsonArray().iterator();
            while (it.hasNext()) if (PLANTS.contains(it.next().getAsString())) it.remove();
        }
        JsonObject spawns = attributes.getAsJsonObject("minecraft:gameplay/natural_mob_spawns").getAsJsonObject("argument").getAsJsonObject("spawns_by_category");
        spawns.add("monster", mobs(b.field_76761_J));
        spawns.add("creature", mobs(b.field_76762_K));
        spawns.add("water_creature", mobs(b.field_76755_L));
        spawns.add("ambient", mobs(b.field_82914_M));
        return j;
    }

    private static JsonArray mobs(List<?> entries) {
        JsonArray out = new JsonArray();
        for (Object o : entries) {
            var e = (Biome.SpawnListEntry) o;
            String id = vanillaId(e.field_76300_b);
            if (id == null || e.field_76292_a <= 0) continue;
            JsonObject m = new JsonObject();
            m.addProperty("type", id);
            int min = Math.max(1, e.field_76301_c), max = Math.max(min, e.field_76299_d);
            if (min == max) m.addProperty("count", min);
            else {
                JsonObject range = new JsonObject();
                range.addProperty("type", "minecraft:uniform");
                range.addProperty("min_inclusive", min);
                range.addProperty("max_inclusive", max);
                m.add("count", range);
            }
            m.addProperty("weight", e.field_76292_a);
            out.add(m);
        }
        return out;
    }

    /** EntityZombieVillager is minecraft:zombie_villager; null for a mod's mob. */
    static String vanillaId(Class<?> legacy) {
        if (!legacy.getName().startsWith("legacybridge.v1122.net.minecraft.entity.")) return null;
        String name = legacy.getSimpleName().replaceFirst("^Entity", "").replaceAll("(?<=[a-z])(?=[A-Z])", "_").toLowerCase(Locale.ROOT);
        Identifier id = Identifier.withDefaultNamespace(name.equals("pig_zombie") ? "zombified_piglin" : name);
        return BuiltInRegistries.ENTITY_TYPE.containsKey(id) ? id.toString() : null;
    }

    private static boolean overrides(Biome b, String method, Class<?>... args) {
        try { return b.getClass().getMethod(method, args).getDeclaringClass() != Biome.class; } catch (NoSuchMethodException e) { return false; }
    }

    private static String hex(int rgb) { return String.format(Locale.ROOT, "#%06x", rgb & 0xFFFFFF); }
}
