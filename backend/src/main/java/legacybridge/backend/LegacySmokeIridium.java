package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Iridium Source 2.0.1 (platinum ore -> iridium through IC2 machines), through its own code: platinum ore generates
 * in the overworld (y 0..15, 100 tries a chunk), nether (netherrack) and end (end stone); every RecipesIC2 recipe reaches
 * the IC2 machine managers with its outputs; the JSON crafting recipe crafts; every item and block has an English name and a
 * model whose texture is in the jar. Skipped (ok) without Iridium Source. With IC2 Classic (no ore washer/centrifuge) the
 * recipe results are only recorded.
 */
final class LegacySmokeIridium {
    private LegacySmokeIridium() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static final String NS = "iridiumsource";
    private static final Map<net.minecraft.resources.ResourceKey<Level>, int[]> AREAS = new LinkedHashMap<>();
    private static MinecraftServerHolder holder;
    private record MinecraftServerHolder(net.minecraft.server.MinecraftServer server) {}
    private static final List<String> failed = new ArrayList<>();

    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath(NS, path); }

    static void run(net.minecraft.server.MinecraftServer server) {
        if (BuiltInRegistries.ITEM.getOptional(id("platina_190")).isEmpty()) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: Iridium Source not loaded"); return; }
        holder = new MinecraftServerHolder(server);
        try {
            namesAndLooks();
            recipes(server.overworld());
            worldgenStart(server);
        } catch (Throwable t) {
            Throwable c = t instanceof java.lang.reflect.InvocationTargetException ite && ite.getCause() != null ? ite.getCause() : t;
            RESULT.put("error", c.toString());
            LegacyBridgeMod.LOG.error("SMOKE iridiumsource: check failed", c);
            failed.add("error");
        }
    }

    // ---- names and textures

    private static void namesAndLooks() {
        var entries = LegacyContent.jarEntries().values().stream().flatMap(java.util.Set::stream).collect(java.util.stream.Collectors.toSet());
        List<String> out = new ArrayList<>(), bad = new ArrayList<>();
        for (var key : BuiltInRegistries.ITEM.keySet()) {
            if (!key.getNamespace().equals(NS)) continue;
            var item = BuiltInRegistries.ITEM.getValue(key);
            legacybridge.v1122.net.minecraft.item.Item legacy = item instanceof LegacyBridgeItem i ? i.legacy() : item instanceof LegacyBridgeBlockItem b ? b.legacy() : null;
            if (legacy == null) { bad.add(key + " not bridged"); continue; }
            for (var v : LegacyContent.variants(legacy, NS, key.getPath())) {
                String model = v.model();
                String tail = model == null ? null : model.substring(model.lastIndexOf('/') + 1);
                boolean named = v.name() != null && !v.name().equals(v.key()) && !v.name().startsWith("item.") && !v.name().startsWith("tile.");
                boolean textured = tail != null && (entries.contains("assets/" + NS + "/textures/items/" + tail + ".png") || entries.contains("assets/" + NS + "/textures/blocks/" + tail + ".png"));
                out.add(key.getPath() + "@" + v.meta() + "=" + v.name() + " [" + model + "]");
                if (!named) bad.add(key.getPath() + "@" + v.meta() + " unnamed (" + v.name() + ")");
                if (!textured) bad.add(key.getPath() + "@" + v.meta() + " no texture for model " + model);
            }
        }
        RESULT.put("items", out.toString());
        RESULT.put("namesAndTextures", bad.isEmpty() && out.size() >= 8 ? "ok" : bad + " (" + out.size() + " variants)");
        if (!bad.isEmpty() || out.size() < 8) failed.add("names");
    }

    // ---- recipes

    private static String name(legacybridge.v1122.net.minecraft.item.ItemStack s) { return LegacySmokeRecipes.stackName(LegacyStacks.toModern(s)); }

    private static legacybridge.v1122.net.minecraft.item.ItemStack stack(String path) {
        return LegacyStacks.toLegacy(new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(id(path))));
    }

    /** What an IC2 machine manager makes of one input: "outputs ... meta ..." or "no recipe". */
    private static String machine(Object manager, legacybridge.v1122.net.minecraft.item.ItemStack in) throws ReflectiveOperationException {
        Class<?> api = Class.forName("ic2.api.recipe.IMachineRecipeManager", true, manager.getClass().getClassLoader());
        Object res = api.getMethod("apply", Object.class, boolean.class).invoke(manager, in, false);
        if (res == null) return "no recipe";
        Object outputs = res.getClass().getMethod("getOutput").invoke(res);
        Object recipe = res.getClass().getMethod("getRecipe").invoke(res);
        Object meta = recipe.getClass().getMethod("getMetaData").invoke(recipe);
        List<String> names = new ArrayList<>();
        for (Object o : (Iterable<?>) outputs) names.add(name((legacybridge.v1122.net.minecraft.item.ItemStack) o));
        return names + " meta " + meta;
    }

    private static void recipes(ServerLevel level) throws ReflectiveOperationException {
        boolean classic = LegacySmokeIc2Classic.loaded();
        ClassLoader cl = ((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(id("platina_190"))).legacy().getClass().getClassLoader();
        Class<?> recipes = Class.forName("ic2.api.recipe.Recipes", true, cl);
        Map<String, String> got = new LinkedHashMap<>();
        for (String ore : new String[]{"ore_overworld", "ore_nether", "ore_end"}) got.put("macerator " + ore, machine(recipes.getField("macerator").get(null), stack(ore)));
        got.put("oreWashing prill", machine(recipes.getField("oreWashing").get(null), stack("prill_platina")));
        got.put("centrifuge platina", machine(recipes.getField("centrifuge").get(null), stack("platina_190")));
        got.put("compressor compound", machine(recipes.getField("compressor").get(null), stack("complex_compound_iridium")));
        boolean ok = true;
        for (var e : got.entrySet()) {
            String v = e.getValue(), k = e.getKey();
            boolean good = k.startsWith("macerator") ? v.startsWith("[" + NS + ":prill_platina@0x1]")
                    : k.startsWith("oreWashing") ? v.contains(NS + ":iridium_191@0x1") && v.contains(NS + ":platina_190@0x1") && v.contains("ic2:") && v.contains("x2]") && v.contains("8000")
                    : k.startsWith("centrifuge") ? v.contains(NS + ":iridium_193@0x1") && v.contains("ic2:") && v.contains("2000")
                    : v.startsWith("[ic2:") ;
            RESULT.put(k, v + (good ? " (ok)" : " (WRONG)"));
            ok &= good;
        }
        if (!ok && classic) RESULT.put("classicNote", "IC2 Classic has no ore washer/centrifuge recipes for these; recorded only, nothing crashed");
        else if (!ok) failed.add("machineRecipes");
        // the JSON crafting recipe: gold dust + iridium 193 + iridium 191
        String want = NS + ":complex_compound_iridium@0x1", crafted = "no recipe";
        for (Object o : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValues()) {
            if (!(o instanceof legacybridge.v1122.net.minecraft.item.crafting.IRecipe r)) continue;
            var res = r.func_77571_b();
            if (res == null || res.func_190926_b() || !name(res).startsWith(want.substring(0, want.length() - 1))) continue;
            crafted = LegacySmokeRecipes.craft(level, LegacySmokeRecipes.grid(r), null);
            if (crafted.startsWith(want)) break;
        }
        RESULT.put("craftingRecipe", crafted);
        if (!crafted.startsWith(want)) failed.add("craftingRecipe");
    }

    // ---- world generation

    private static void worldgenStart(net.minecraft.server.MinecraftServer server) {
        int base = 3000 + (int) (System.currentTimeMillis() / 1000 % 100000) * 4; // a new spot each run: the smoke world is kept
        record Spot(net.minecraft.resources.ResourceKey<Level> dim, int cx, int cz) {}
        // the end's ground is the main island around 0,0 (chunks 0..2 are inside it); the others are fresh
        for (var s : new Spot[]{new Spot(Level.OVERWORLD, base, -4000), new Spot(Level.NETHER, base, -4000), new Spot(Level.END, 0, 0)}) {
            ServerLevel l = server.getLevel(s.dim);
            if (l == null) { failed.add("no " + s.dim.identifier()); continue; }
            for (int dx = 0; dx <= 2; dx++) for (int dz = 0; dz <= 2; dz++) { l.setChunkForced(s.cx + dx, s.cz + dz, true); l.getChunk(s.cx + dx, s.cz + dz); }
            AREAS.put(s.dim, new int[]{s.cx, s.cz});
        }
    }

    static void finish() {
        if (holder == null) { RESULT.putIfAbsent("status", "ok"); return; }
        for (var e : AREAS.entrySet()) {
            ServerLevel l = holder.server.getLevel(e.getKey());
            int x0 = e.getValue()[0] * 16, z0 = e.getValue()[1] * 16;
            Map<String, Integer> counts = new TreeMap<>();
            int[] y = {Integer.MAX_VALUE, Integer.MIN_VALUE};
            for (BlockPos p : BlockPos.betweenClosed(new BlockPos(x0, l.getMinY(), z0), new BlockPos(x0 + 47, l.getMaxY(), z0 + 47))) {
                var s = l.getBlockState(p);
                if (!(s.getBlock() instanceof LegacyBridgeBlock)) continue;
                String path = BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString();
                if (!path.startsWith(NS + ":")) continue;
                counts.merge(path, 1, Integer::sum);
                y[0] = Math.min(y[0], p.getY()); y[1] = Math.max(y[1], p.getY());
            }
            String dim = e.getKey().identifier().getPath();
            l.setChunkForced(e.getValue()[0], e.getValue()[1], false);
            String want = dim.equals("overworld") ? NS + ":ore_overworld" : dim.equals("the_nether") ? NS + ":ore_nether" : NS + ":ore_end";
            int n = counts.getOrDefault(want, 0);
            // overworld: asked for y 0..14 (a vein reaches a block or two further); nether and end: anywhere the host block is
            boolean good = n > 0 && counts.size() == 1 && (!dim.equals("overworld") || (y[0] >= -2 && y[1] <= 17));
            RESULT.put("worldgen " + dim, n + " ore blocks, y " + (n == 0 ? "-" : y[0] + ".." + y[1]) + (good ? " (ok)" : " (WRONG: " + counts + ")"));
            if (!good) failed.add("worldgen " + dim);
        }
        RESULT.put("status", failed.isEmpty() ? "ok" : String.join("; ", failed));
    }
}
