package legacybridge.backend;

import com.google.gson.JsonParser;
import java.util.HashSet;
import java.util.Set;
import legacybridge.v1122.net.minecraft.world.biome.BridgedBiome;
import legacybridge.v1122.net.minecraft.init.Biomes;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * 1.12.2 mods list the biomes in init ({@code ForgeRegistries.BIOMES.getValues()}, Chickens' spawn list) before any world exists, and
 * read {@code Biomes.HELL} and friends. Here every vanilla biome gets a BridgedBiome early: types from the vanilla/NeoForge
 * biome tag files on the classpath, climate guessed from them (the first real world lookup corrects both, see BridgedBiome.early).
 * shortcut: the climate guess is three steps (cold 0.0, hot 2.0, else 0.8); 1.12.2's fixed Biomes.* fields are mapped for the
 * ones mods compare against (plains, desert, hills, forest, swamp, hell, ice plains, jungle, mushroom), the rest stay null.
 */
final class LegacyBiomes {
    private LegacyBiomes() {}

    static void bootstrap() {
        int n = 0;
        try {
            for (var f : net.minecraft.world.level.biome.Biomes.class.getFields()) {
                if (!(f.get(null) instanceof net.minecraft.resources.ResourceKey<?> k)) continue;
                String id = k.identifier().toString();
                Set<String> types = typesOf(id);
                float temp = types.contains("COLD") || types.contains("SNOWY") ? 0F : types.contains("HOT") ? 2F : 0.8F;
                float rain = types.contains("DRY") ? 0F : types.contains("WET") ? 0.9F : 0.4F;
                var b = BridgedBiome.early(id, types, new float[] {temp, rain});
                if (ForgeRegistries.BIOMES.getValue(b.getRegistryName()) == null) ForgeRegistries.BIOMES.register(b);
                n++;
            }
            Biomes.field_76772_c = byId("minecraft:plains"); Biomes.field_76769_d = byId("minecraft:desert"); Biomes.field_76770_e = byId("minecraft:windswept_hills");
            Biomes.field_76767_f = byId("minecraft:forest"); Biomes.field_76780_h = byId("minecraft:swamp"); Biomes.field_76778_j = byId("minecraft:nether_wastes");
            Biomes.field_76774_n = byId("minecraft:snowy_plains"); Biomes.field_76782_w = byId("minecraft:jungle"); Biomes.field_76789_p = byId("minecraft:mushroom_fields");
            // the hill variants are gone from the game: their flat biome stands in
            Biomes.field_76768_g = byId("minecraft:taiga"); Biomes.field_76784_u = Biomes.field_76768_g; Biomes.field_76785_t = Biomes.field_76767_f; Biomes.field_76792_x = Biomes.field_76782_w;
            Biomes.field_150588_X = byId("minecraft:savanna"); Biomes.field_76779_k = byId("minecraft:the_end");
        } catch (ReflectiveOperationException | RuntimeException e) {
            LegacyBridgeMod.LOG.warn("vanilla biomes for legacy mods: {}", e.toString());
        }
        LegacyBridgeMod.LOG.info("{} vanilla biomes bridged early for legacy mods", n);
    }

    private static BridgedBiome byId(String id) { return BridgedBiome.early(id, Set.of(), new float[] {0.8F, 0.4F}); } // already made above

    private static Set<String> typesOf(String id) {
        Set<String> out = new HashSet<>();
        for (String t : legacybridge.v1122.net.minecraftforge.common.BiomeDictionary.Type.names()) {
            String tag = "is_" + t.toLowerCase(java.util.Locale.ROOT);
            for (String ns : new String[] {"c", "minecraft"}) if (inTag(ns, tag, id, 0)) out.add(t);
        }
        if (inTag("minecraft", "is_taiga", id, 0)) { out.add("FOREST"); out.add("CONIFEROUS"); } // as NeoForgeWorldAccess.biomeTypes
        return out;
    }

    /** Is the biome in that tag file (nested #tags followed, 4 levels)? */
    private static boolean inTag(String ns, String tag, String id, int depth) {
        if (depth > 4) return false;
        try (var in = LegacyBiomes.class.getClassLoader().getResourceAsStream("data/" + ns + "/tags/worldgen/biome/" + tag + ".json")) {
            if (in == null) return false;
            for (var v : JsonParser.parseReader(new java.io.InputStreamReader(in)).getAsJsonObject().getAsJsonArray("values")) {
                String s = v.isJsonObject() ? v.getAsJsonObject().get("id").getAsString() : v.getAsString();
                if (s.startsWith("#")) { String[] p = s.substring(1).split(":", 2); if (inTag(p[0], p[1], id, depth + 1)) return true; }
                else if (s.equals(id)) return true;
            }
        } catch (java.io.IOException | RuntimeException e) { /* an unreadable tag file: no type */ }
        return false;
    }
}
