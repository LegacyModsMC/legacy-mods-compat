package legacybridge.backend;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Pure string rules for matching a 1.12.2 translation key ("ic2.resource.copper_ore",
 * "tile.compactsolars:low_voltage_block") to lang keys and model files (D15). No Minecraft types,
 * so it's unit-tested on its own (LegacyNamesTest).
 */
final class LegacyNames {
    private LegacyNames() {}

    /** "item.ic2.foo.name" -> "ic2.foo": drops 1.12.2's item./tile. prefix and .name suffix. */
    static String strip(String key) {
        for (String prefix : new String[]{"item.", "tile."}) if (key.startsWith(prefix)) key = key.substring(prefix.length());
        return key.endsWith(".name") ? key.substring(0, key.length() - 5) : key;
    }

    /** A name to show: a raw key the mod's language files lack (BuildCraft's "item.globOil") as words, "Glob Oil"; anything else as it is. */
    static String readable(String name) {
        if (name == null || !name.matches("(item|tile)\\.[\\w.:]+")) return name;
        var out = new StringBuilder();
        for (String word : strip(name).split("[._:]+|(?<=[a-z0-9])(?=[A-Z])")) if (!word.isEmpty()) out.append(out.isEmpty() ? "" : " ").append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        return out.toString();
    }

    /** The forms a lang file might use for a key, most specific first. */
    static List<String> keyForms(String key) {
        List<String> out = new ArrayList<>();
        if (key == null) return out;
        out.add(key + ".name");
        out.add(key);
        String k = strip(key);
        int dot = k.indexOf('.');
        if (dot > 0) { out.add(k.substring(dot + 1)); out.add(k.substring(dot + 1) + ".name"); }
        out.add(k);
        return out;
    }

    /** "ic2:block/resource/copper_ore" etc. if {@code entries} (jar entry names) has such a model; else null. */
    // shortcut: matches 1.12.2 model files by name (exact path, else shortest path ending in it); upgrade to the mods' own model registration once legacy client code runs (D15).
    static String model(Collection<String> entries, String namespace, String key, String registryPath, boolean block) {
        List<String> paths = candidates(namespace, key, registryPath);
        String[] kinds = block ? new String[]{"block", "item"} : new String[]{"item", "block"};
        for (String p : paths)
            for (String kind : kinds) {
                String prefix = "assets/" + namespace + "/models/" + kind + "/", best = null;
                for (String e : entries) {
                    if (!e.startsWith(prefix) || !e.endsWith(".json")) continue;
                    String rel = e.substring(prefix.length(), e.length() - 5);
                    if ((rel.equals(p) || rel.endsWith("/" + p)) && (best == null || rel.length() < best.length())) best = rel;
                }
                if (best != null) return namespace + ":" + kind + "/" + best;
            }
        return null;
    }

    /** File names a 1.12.2 key might map to, best first: "ic2.ingot.alloy" -> ingot/alloy, ingot_alloy, alloy_ingot, ... */
    static List<String> candidates(String namespace, String key, String registryPath) {
        List<String> paths = new ArrayList<>();
        if (key != null) {
            String k = strip(key);
            if (k.startsWith(namespace + ".") || k.startsWith(namespace + ":")) k = k.substring(namespace.length() + 1);
            if (k.endsWith("_block")) paths.add(k.substring(0, k.length() - 6).replace('.', '/')); // low_voltage_block -> low_voltage
            String[] parts = k.split("\\.");
            paths.add(String.join("/", parts));                    // ingot.alloy -> .../ingot/alloy
            paths.add(String.join("_", parts));                    // wall.black -> .../wall_black
            List<String> rev = new ArrayList<>(List.of(parts));
            Collections.reverse(rev);
            paths.add(String.join("_", rev));                      // sapling.rubber -> .../rubber_sapling
            String snake = k.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(java.util.Locale.ROOT);
            if (!snake.equals(k)) paths.add(snake.replace('.', '/')); // advancedDrill -> .../advanced_drill (GraviSuite)
        }
        paths.add(registryPath);
        return paths;
    }

    /** A single texture under textures/blocks named like the key ("ic2.fence.iron" -> fence_iron), as "ns:blocks/..."; else null. */
    static String texture(Collection<String> entries, String namespace, String key, String registryPath) {
        String prefix = "assets/" + namespace + "/textures/blocks/";
        for (String p : candidates(namespace, key, registryPath)) {
            String best = null;
            for (String e : entries) {
                if (!e.startsWith(prefix) || !e.endsWith(".png")) continue;
                String rel = e.substring(prefix.length(), e.length() - 4);
                if ((rel.equals(p) || rel.endsWith("/" + p)) && (best == null || rel.length() < best.length())) best = rel;
            }
            if (best != null) return namespace + ":blocks/" + best;
        }
        return null;
    }

    /**
     * Face textures for a block drawn by the mod's own code in 1.12.2 (IC2 machines): files named
     * "<name>_front.png", "_top", "_bottom", "_leftrightback"... under textures/blocks. Returns
     * front/side/top/bottom texture ids, or null if there's no front or side.
     */
    // shortcut: IC2's face-naming convention only; other mods' code-drawn blocks stay without a model until legacy client code runs (D15).
    static java.util.Map<String, String> faces(Collection<String> entries, String namespace, String name) {
        String prefix = "assets/" + namespace + "/textures/blocks/";
        java.util.Map<String, String> found = new java.util.HashMap<>();
        for (String e : entries) {
            if (!e.startsWith(prefix) || !e.endsWith(".png")) continue;
            String rel = e.substring(prefix.length(), e.length() - 4), file = rel.substring(rel.lastIndexOf('/') + 1);
            if (!file.startsWith(name + "_")) continue;
            String face = file.substring(name.length() + 1);
            String id = namespace + ":blocks/" + rel;
            String old = found.get(face);
            if (old == null || id.length() < old.length()) found.put(face, id);
        }
        String front = first(found, "front", "frontback", "side", "leftrightback", "leftright", "still"); // still: fluids
        String side = first(found, "leftrightback", "leftright", "side", "back", "frontback", "front", "still");
        if (front == null || side == null) return null;
        String top = first(found, "top", "topbottom"), bottom = first(found, "bottom", "topbottom", "top");
        if (top == null) top = side;       // e.g. fluids: still texture everywhere
        if (bottom == null) bottom = top;
        return java.util.Map.of("front", front, "side", side, "top", top, "bottom", bottom);
    }

    private static String first(java.util.Map<String, String> found, String... faces) {
        for (String f : faces) if (found.containsKey(f)) return found.get(f);
        return null;
    }
}
