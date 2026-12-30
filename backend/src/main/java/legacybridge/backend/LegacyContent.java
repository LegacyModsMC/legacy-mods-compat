package legacybridge.backend;

import legacybridge.facade.lifecycle.LegacyModContainer;
import legacybridge.v1122.net.minecraft.item.ItemBlock;
import legacybridge.v1122.net.minecraftforge.fml.common.Loader;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.ZipFile;

/**
 * What the player sees of bridged legacy content (DECISIONS D15): each legacy item's variants
 * (1.12.2 metadata), their English names and their models, all read from the mods' own jars.
 * A modern stack carries its legacy metadata as custom model data string 0, which the generated
 * item model definitions select on.
 */
public final class LegacyContent {
    private LegacyContent() {}

    /** A legacy (item, metadata) pair as the player sees it. */
    public record Variant(int meta, String key, String name, String model) {}

    private static final Map<legacybridge.v1122.net.minecraft.item.Item, List<Variant>> VARIANTS = new IdentityHashMap<>();
    private static Map<String, String> english;
    private static final Map<String, Set<String>> JAR_ENTRIES = new HashMap<>();

    // ---- stacks

    public static ItemStack stack(Item modern, int meta) {
        ItemStack s = new ItemStack(modern);
        if (meta != 0) s.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(Integer.toString(meta)), List.of()));
        return s;
    }

    /** A stack of a variant at a charge level (custom model data strings: metadata, level). */
    public static ItemStack stack(Item modern, int meta, int level) {
        ItemStack s = new ItemStack(modern);
        s.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(Integer.toString(meta), Integer.toString(level)), List.of()));
        return s;
    }

    /** A stack of a variant with its level ("" if none) and its NBT variant key (custom model data strings 0-2). */
    public static ItemStack stack(Item modern, int meta, String level, String key) {
        ItemStack s = new ItemStack(modern);
        s.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(Integer.toString(meta), level, key), List.of()));
        return s;
    }

    /** The NBT variant key a stack carries (custom model data string 2), or null. */
    public static String keyOf(ItemStack stack) {
        CustomModelData d = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        return d == null || d.strings().size() < 3 ? null : d.strings().get(2);
    }

    // ---- NBT variants (IC2 cables: copper/tin/gold/glass, insulation; all metadata 0)

    private static final Map<legacybridge.v1122.net.minecraft.item.Item, List<legacybridge.v1122.net.minecraft.item.ItemStack>> SUB_ITEMS = new IdentityHashMap<>();

    /** The item's own list of what it comes as (1.12.2 getSubItems for its creative tab), NBT included. */
    public static synchronized List<legacybridge.v1122.net.minecraft.item.ItemStack> subItems(legacybridge.v1122.net.minecraft.item.Item legacy) {
        return SUB_ITEMS.computeIfAbsent(legacy, l -> {
            var out = legacybridge.v1122.net.minecraft.util.NonNullList.<legacybridge.v1122.net.minecraft.item.ItemStack>func_191196_a();
            try {
                if (l.func_77640_w() != null) l.func_150895_a(l.func_77640_w(), out);
            } catch (RuntimeException | LinkageError e) {
                LegacyBridgeMod.LOG.debug("getSubItems of {} failed", l, e);
            }
            return List.copyOf(out);
        });
    }

    /** Loading is over: an item may list more now than while items were being registered (a spawn egg per mob). */
    static synchronized void loaded() { SUB_ITEMS.clear(); }

    private static final Map<legacybridge.v1122.net.minecraft.item.Item, Boolean> NBT_KEYED = new IdentityHashMap<>();

    /**
     * True if the item tells variants apart by NBT, not metadata: some of its sub-items have NBT and an
     * unlocalized name no metadata variant has. Those carry their key (custom model data 2) for name and model.
     */
    public static synchronized boolean nbtKeyed(legacybridge.v1122.net.minecraft.item.Item legacy, String namespace, String registryPath) {
        return NBT_KEYED.computeIfAbsent(legacy, l -> {
            Set<String> metaKeys = new HashSet<>();
            for (Variant v : variants(l, namespace, registryPath)) metaKeys.add(String.valueOf(v.key()));
            for (var s : subItems(l)) if (s.func_77978_p() != null && !metaKeys.contains(String.valueOf(unlocalized(s)))) return true;
            return false;
        });
    }

    /** The unlocalized name of a whole stack (NBT included), or null. */
    static String unlocalized(legacybridge.v1122.net.minecraft.item.ItemStack s) {
        try { return s.func_77973_b().func_77667_c(s); } catch (Throwable t) { return null; }
    }

    /** The English name for an unlocalized key. */
    public static String nameOfKey(String key, String registryPath) { return name(key, registryPath); }

    /** The model for an NBT variant key, or null. */
    public static synchronized String keyModel(String namespace, String key, String registryPath) { return model(namespace, key, registryPath, false); }

    public static int metaOf(ItemStack stack) {
        CustomModelData d = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        if (d == null || d.strings().isEmpty()) return 0;
        try { return Integer.parseInt(d.strings().get(0)); } catch (NumberFormatException e) { return 0; }
    }

    // ---- variants

    /** Variants of a legacy item: just metadata 0 unless it has subtypes, then every metadata with a distinct name key. */
    public static synchronized List<Variant> variants(legacybridge.v1122.net.minecraft.item.Item legacy, String namespace, String registryPath) {
        return VARIANTS.computeIfAbsent(legacy, l -> {
            List<Variant> out = new ArrayList<>();
            Set<String> seenKeys = new HashSet<>();
            // shortcut: probes metadata 0..1023 for items with subtypes, stopping after 64 in a row with nothing new
            // (asking for a name is slow, ~1 ms); enough for IC2's dense enums, raise if a mod spaces its ids out.
            int max = l.func_77614_k() ? 1024 : 1, lastNew = 0;
            for (int meta = 0; meta < max && meta - lastNew <= 64; meta++) {
                String key = unlocalized(l, meta);
                if (meta > 0 && key == null || seenKeys.contains(String.valueOf(key))) continue; // a repeat: no model lookup
                String model = model(namespace, key, registryPath, l instanceof ItemBlock);
                if (model == null && meta == 0 && !levelModels(namespace, registryPath).isEmpty()) model = levelModels(namespace, registryPath).get(0);
                // a model-less variant must at least have a real English name, so junk metadata can't flood the tab
                if (meta > 0 && model == null && name(key, registryPath).equals(key)) continue;
                // no name, a model only by the item's own name, and the mod doesn't list it: junk too (Baubles' ring had 1023 of them)
                int m = meta;
                if (meta > 0 && name(key, registryPath).equals(key) && model.equals(LegacyNames.model(under("assets/" + namespace + "/models/"), namespace, null, registryPath, l instanceof ItemBlock))
                        && subItems(l).stream().noneMatch(s -> s.func_77960_j() == m)) continue;
                seenKeys.add(String.valueOf(key));
                lastNew = meta;
                out.add(new Variant(meta, key, name(key, registryPath), model));
            }
            return List.copyOf(out);
        });
    }

    public static String name(legacybridge.v1122.net.minecraft.item.Item legacy, String namespace, String registryPath, int meta) {
        for (Variant v : variants(legacy, namespace, registryPath)) if (v.meta() == meta) return v.name();
        return name(unlocalized(legacy, meta), registryPath);
    }

    /** The colour of the item's name with that metadata: 1.12.2's getRarity, which may be a mod's own kind (the Aether's loot). */
    static net.minecraft.ChatFormatting colour(legacybridge.v1122.net.minecraft.item.Item legacy, int meta) {
        try { return net.minecraft.ChatFormatting.valueOf(legacy.func_77613_e(new legacybridge.v1122.net.minecraft.item.ItemStack(legacy, 1, meta)).field_77937_e.name()); }
        catch (RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.debug("legacy getRarity of {} failed", legacy.getRegistryName(), e); return net.minecraft.ChatFormatting.WHITE; }
    }

    /** Today's rarity of that colour as the item's default; a colour with none, and a variant with another one, comes along with the name. */
    static void rarities(net.neoforged.neoforge.event.ModifyDefaultComponentsEvent event) {
        for (var b : LegacyRegistration.bridgedItems())
            event.modify(b.modern(), (components, context, item) -> {
                var colour = colour(b.legacy(), 0);
                for (var r : net.minecraft.world.item.Rarity.values()) if (r.color() == colour) components.set(net.minecraft.core.component.DataComponents.RARITY, r);
            });
    }

    static net.minecraft.network.chat.Component coloured(String name, legacybridge.v1122.net.minecraft.item.Item legacy, net.minecraft.world.item.ItemStack stack) {
        var text = net.minecraft.network.chat.Component.literal(name);
        var own = colour(legacy, legacy.func_77614_k() ? metaOf(stack) : 0);
        return own == stack.getOrDefault(net.minecraft.core.component.DataComponents.RARITY, net.minecraft.world.item.Rarity.COMMON).color() ? text : text.withStyle(own);
    }

    private static String unlocalized(legacybridge.v1122.net.minecraft.item.Item legacy, int meta) {
        try {
            return legacy.func_77667_c(new legacybridge.v1122.net.minecraft.item.ItemStack(legacy, 1, meta));
        } catch (Throwable t) {
            return null;
        }
    }

    private static String name(String key, String registryPath) {
        Map<String, String> en = english();
        for (String k : LegacyNames.keyForms(key)) { String v = en.get(k); if (v != null) return v; }
        return key != null ? key : registryPath;
    }

    /**
     * Models per charge level that ship with the jar, e.g. ic2:item/battery/re_battery_0..4: the model ids
     * in level order, or an empty list. Found by the item's registry path with _0, _1, ... in any item folder.
     */
    public static synchronized List<String> levelModels(String namespace, String registryPath) {
        String prefix = "assets/" + namespace + "/models/item/", tail = "/" + registryPath + "_0.json";
        for (String e : under(prefix)) {
            if (!e.endsWith(tail)) continue;
            String base = e.substring(prefix.length(), e.length() - "0.json".length()); // battery/re_battery_
            List<String> out = new ArrayList<>();
            for (int i = 0; entrySet().contains(prefix + base + i + ".json"); i++) out.add(namespace + ":item/" + base + i);
            return out;
        }
        return List.of();
    }

    /** A placed block's model from the legacy block's own name (for blocks no block item places). */
    public static synchronized String blockModel(legacybridge.v1122.net.minecraft.block.Block legacy, String namespace, String registryPath) {
        String key;
        try { key = legacy.func_149739_a(); } catch (RuntimeException e) { key = null; }
        return model(namespace, key, registryPath, true);
    }

    /** The mod's own model for a key; else, for a block its code drew in 1.12.2 (IC2 machines), a generated cube from its face textures. */
    private static String model(String namespace, String key, String registryPath, boolean block) {
        String m = LegacyNames.model(under("assets/" + namespace + "/models/"), namespace, key, registryPath, block);
        // a flat item model can't be drawn as a placed block: for blocks, try the cube fallbacks first
        boolean itemModelForBlock = m != null && block && m.startsWith(namespace + ":item/");
        if (m != null && !itemModelForBlock || key == null) return m;
        String fallback = fallbackModel(namespace, key, registryPath, block);
        return fallback != null ? fallback : m;
    }

    private static String fallbackModel(String namespace, String key, String registryPath, boolean block) {
        String k = LegacyNames.strip(key);
        String name = k.substring(Math.max(k.lastIndexOf('.'), k.lastIndexOf(':')) + 1);
        Map<String, String> faces = LegacyNames.faces(under("assets/" + namespace + "/textures/blocks/"), namespace, name);
        if (faces == null) { // a single texture named like it (IC2's fence_iron, explosive/dynamite) on every side
            String tex = LegacyNames.texture(under("assets/" + namespace + "/textures/blocks/"), namespace, key, registryPath);
            if (tex != null) faces = Map.of("front", tex, "side", tex, "top", tex, "bottom", tex);
        }
        if (faces != null) {
            String id = namespace + ":block/legacybridge/" + name.toLowerCase(java.util.Locale.ROOT); // a 1.12.2 name may have capitals
            GENERATED_MODELS.put(id, faces);
            return id;
        }
        if (!block) { // an item model of that name in any item folder (IC2: item/resource/resin for ic2.misc_resource.resin)
            String prefix = "assets/" + namespace + "/models/item/", tail = "/" + name + ".json";
            String found = null;
            for (String e : under(prefix))
                if (e.endsWith(tail) && (found == null || e.length() < found.length())) found = e;
            return found == null ? null : namespace + ":item/" + found.substring(prefix.length(), found.length() - ".json".length());
        }
        // last resort: the model the mod's own 1.12.2 blockstate file names (IC2 leaves -> vanilla birch_leaves)
        String bs = jarText("assets/" + namespace + "/blockstates/" + registryPath + ".json");
        String fromState = bs == null ? null : LegacyModelFixes.blockstateModel(bs, name);
        if (fromState == null) return null;
        String ns = fromState.substring(0, fromState.indexOf(':'));
        boolean exists = ns.equals("minecraft") || hasEntry("assets/" + ns + "/models/" + fromState.substring(ns.length() + 1) + ".json");
        return exists ? fromState : null;
    }

    /** Open jars, kept: opening a mod jar costs tens of milliseconds and jarText is called a lot while assets are made. */
    private static final Map<String, ZipFile> OPEN = new HashMap<>();

    /** A text file from whichever legacy jar has it, or null. */
    static synchronized String jarText(String entry) {
        byte[] bytes = jarBytes(entry);
        return bytes == null ? null : new String(bytes, StandardCharsets.UTF_8);
    }

    static synchronized byte[] jarBytes(String entry) {
        for (var e : jarEntries().entrySet()) {
            if (!e.getValue().contains(entry)) continue;
            try {
                ZipFile z = OPEN.get(e.getKey());
                if (z == null) OPEN.put(e.getKey(), z = new ZipFile(e.getKey()));
                return z.getInputStream(z.getEntry(entry)).readAllBytes();
            } catch (IOException ex) {
                return null;
            }
        }
        return null;
    }

    private static final Map<String, Map<String, String>> GENERATED_MODELS = new LinkedHashMap<>();
    /** Cube models to generate: model id -> front/side/top/bottom texture ids. */
    public static synchronized Map<String, Map<String, String>> generatedModels() { return Map.copyOf(GENERATED_MODELS); }

    private static synchronized List<String> allEntries() {
        if (allEntries == null) { allEntries = new ArrayList<>(); jarEntries().values().forEach(allEntries::addAll); }
        return allEntries;
    }
    private static List<String> allEntries;
    /** The jar entries in one folder, in the same order: every variant's model is looked up in there, several times. */
    private static synchronized List<String> under(String folder) {
        return UNDER.computeIfAbsent(folder, f -> allEntries().stream().filter(e -> e.startsWith(f)).toList());
    }
    private static final Map<String, List<String>> UNDER = new HashMap<>();
    private static Set<String> entrySet;
    static boolean hasEntry(String entry) { return entrySet().contains(entry); }
    private static synchronized Set<String> entrySet() { if (entrySet == null) entrySet = new HashSet<>(allEntries()); return entrySet; }

    // ---- the mods' jars

    static synchronized Map<String, Set<String>> jarEntries() {
        if (JAR_ENTRIES.isEmpty()) {
            for (Object o : Loader.instance().getActiveModList()) {
                LegacyModContainer c = (LegacyModContainer) o;
                Set<String> names = new HashSet<>();
                try (ZipFile z = new ZipFile(c.getSource())) {
                    z.stream().forEach(e -> names.add(e.getName()));
                } catch (IOException e) {
                    LegacyBridgeMod.LOG.warn("can't read {}: {}", c.getSource(), e.toString());
                }
                JAR_ENTRIES.put(c.getSource().getAbsolutePath(), names);
            }
        }
        return JAR_ENTRIES;
    }

    /** English strings from every legacy jar: 1.12.2 assets/x/lang/en_us.lang and IC2-style lang_x/en_us.properties. */
    static String englishString(String key) { return english().get(key); }

    private static synchronized Map<String, String> english() {
        if (english != null) return english;
        Map<String, String> m = new HashMap<>();
        for (String jar : jarEntries().keySet()) {
            try (ZipFile z = new ZipFile(jar)) {
                for (var e : Collections.list(z.entries())) {
                    String n = e.getName().toLowerCase(Locale.ROOT);
                    if (!(n.endsWith("/en_us.lang") || n.endsWith("/en_us.properties")) || !n.startsWith("assets/")) continue;
                    try (InputStream in = z.getInputStream(e)) {
                        for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                            line = line.strip();
                            int eq = line.indexOf('=');
                            if (line.isEmpty() || line.startsWith("#") || eq <= 0) continue;
                            m.putIfAbsent(line.substring(0, eq).strip(), line.substring(eq + 1).strip());
                        }
                    }
                }
            } catch (IOException e) {
                LegacyBridgeMod.LOG.warn("can't read lang from {}: {}", jar, e.toString());
            }
        }
        LegacyBridgeMod.LOG.info("legacy English strings: {}", m.size());
        return english = m;
    }
}
