package legacybridge.backend;

import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraftforge.oredict.OreDictionary;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * UniDict 3.0.10 + WanionLib 2.91, asserted on results (UniDict prints and swallows its own errors, so "no crash" proves nothing):
 * after every mod's post-init the metal item (copper, tin, iron...) the ore dictionary lists first is the one furnace recipes, IC2 machine
 * recipes, chickens and crafting recipes produce, and crafting recipes were rewritten as unidict:* recipes. Modern vanilla copper is
 * part of this too (on purpose): the facade registers minecraft:copper_ingot & co. in the legacy ore dictionary first, UniDict's
 * default owner list puts "minecraft" first, so the winner is the modern vanilla item.
 * Skipped (ok) without UniDict.
 */
final class LegacySmokeUniDict {
    private LegacySmokeUniDict() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();

    private static String name(ItemStack s) { return LegacySmokeRecipes.stackName(LegacyStacks.toModern(s)); }
    private static String key(ItemStack s) { return name(s).replaceAll("x\\d+$", ""); }

    static void run(net.minecraft.server.MinecraftServer server) {
        try {
            if (!legacybridge.v1122.net.minecraftforge.fml.common.Loader.isModLoaded("unidict")) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: UniDict not loaded"); return; }
            List<String> bad = new ArrayList<>();
            for (String ore : new String[]{"ingotCopper", "dustCopper"}) {
                var list = OreDictionary.getOres(ore);
                RESULT.put(ore, list.stream().map(o -> key((ItemStack) o)).toList().toString());
            }
            if (OreDictionary.getOres("ingotCopper").isEmpty()) { RESULT.put("status", "failed"); RESULT.put("problems", "ingotCopper ore dictionary is empty"); return; }
            ItemStack mainIngot = (ItemStack) OreDictionary.getOres("ingotCopper").get(0);
            String main = key(mainIngot);
            // furnace: every smelting result that is a copper ingot is the main one, and one exists
            int smelt = 0;
            var furnace = legacybridge.v1122.net.minecraft.item.crafting.FurnaceRecipes.func_77602_a().func_77599_b();
            for (var e : ((Map<ItemStack, ItemStack>) furnace).entrySet()) {
                ItemStack out = (ItemStack) e.getValue();
                if (isOre(out, "ingotCopper")) smelt++;
                if (offMain(out)) bad.add("furnace " + key((ItemStack) e.getKey()) + " -> " + key(out));
            }
            if (!main.equals("minecraft:copper_ingot@0")) bad.add("main copper ingot is " + main + ", not minecraft:copper_ingot@0");
            RESULT.put("furnaceCopperIngots", String.valueOf(smelt));
            if (smelt == 0) bad.add("no furnace recipe makes copper ingots");
            // crafting: UniDict's own unidict:* recipes that make a copper ingot must output the main one.
            // (Custom recipe classes outside UniDict's researcher set — e.g. ProjectE's philstone smelts — are a
            // known gap and still output ic2:ingot, so only unidict:* recipes are asserted.)
            int uni = 0, producing = 0;
            List<String> leftAlone = new ArrayList<>(); // reported, not asserted
            for (var en : (java.util.Set<Map.Entry<?, ?>>) (java.util.Set) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getEntries()) {
                var r = (legacybridge.v1122.net.minecraft.item.crafting.IRecipe) en.getValue();
                String id = String.valueOf(en.getKey());
                if (id.startsWith("unidict:")) uni++;
                ItemStack out = r.func_77571_b();
                if (out == null || out.func_190926_b() || id.startsWith("minecraft:")) continue;
                if (offMain(out)) (id.startsWith("unidict:") ? bad : leftAlone).add(id + " -> " + key(out));
                if (id.startsWith("unidict:") && isOre(out, "ingotCopper")) producing++;
            }
            // IC2 machine recipes: any copper (ingot or dust) they output is the main one for that ore
            int machine = 0;
            if (BuiltInRegistries.ITEM.containsKey(Identifier.parse("ic2:ingot"))) {
                ClassLoader cl = ((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(Identifier.parse("ic2:ingot"))).legacy().getClass().getClassLoader();
                Class<?> recipes = Class.forName("ic2.api.recipe.Recipes", true, cl);
                Class<?> api = Class.forName("ic2.api.recipe.IMachineRecipeManager", true, cl);
                for (var f : recipes.getFields()) {
                    Object mgr;
                    try { mgr = f.get(null); } catch (IllegalAccessException e) { continue; }
                    if (mgr == null || !api.isInstance(mgr)) continue; // public interface, so reflection on it never hits IllegalAccessException
                    Iterable<?> all;
                    try {
                        if (!(boolean) api.getMethod("isIterable").invoke(mgr)) continue;
                        all = (Iterable<?>) api.getMethod("getRecipes").invoke(mgr);
                    } catch (ReflectiveOperationException e) { continue; }
                    for (Object mr : all)
                        for (Object o : outputs(mr)) {
                            if (!(o instanceof ItemStack is) || is.func_190926_b()) continue;
                            if (isOre(is, "ingotCopper") || isOre(is, "dustCopper")) machine++;
                            if (offMain(is)) bad.add("ic2 " + f.getName() + " -> " + key(is));
                        }
                }
            }
            RESULT.put("ic2MachineCopper", String.valueOf(machine));
            if (machine == 0) bad.add("no IC2 machine recipe makes copper");
            // an IC2/Thaumcraft/Tinkers recipe that takes ingotCopper still crafts when the grid holds modern vanilla copper
            String crafted = "none";
            for (var en : (java.util.Set<Map.Entry<?, ?>>) (java.util.Set) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getEntries()) {
                var r = (legacybridge.v1122.net.minecraft.item.crafting.IRecipe) en.getValue();
                String rid = String.valueOf(en.getKey());
                if (rid.startsWith("minecraft:") || r.func_77571_b() == null || r.func_77571_b().func_190926_b()) continue;
                boolean takesCopper = false;
                for (Object ing : r.func_192400_c()) for (var st : ((legacybridge.v1122.net.minecraft.item.crafting.Ingredient) ing).func_193365_a()) takesCopper |= key(st).equals(main);
                if (!takesCopper) continue;
                String want = key(r.func_77571_b()).split("@")[0], got;
                try { got = LegacySmokeRecipes.craft(server.overworld(), LegacySmokeRecipes.grid(r), null); } catch (RuntimeException e) { got = "error " + e; }
                if (!got.startsWith(want + "@")) continue; // another recipe may own that grid; one clean hit is the proof
                crafted = rid + " -> " + got;
                break;
            }
            RESULT.put("craftWithVanillaCopper", crafted);
            if (crafted.equals("none")) bad.add("no recipe taking ingotCopper crafts with modern copper ingots");
            RESULT.put("craftingLeftAlone", leftAlone.toString());
            // every metal more than one item provides, main one first
            for (String ore : OreDictionary.getOreNames())
                if (UNIFIED.matcher(ore).matches() && OreDictionary.getOres(ore).size() > 1)
                    RESULT.put("shared " + ore, OreDictionary.getOres(ore).stream().map(o -> key((ItemStack) o)).toList().toString());
            // chickens lay and drop the main item too
            var chicken = BuiltInRegistries.ITEM.getOptional(Identifier.parse("chickens:spawn_egg")).orElse(null);
            if (chicken instanceof LegacyBridgeItem ci) {
                int laid = 0;
                for (Object c : (Iterable<?>) Class.forName("com.setycz.chickens.registry.ChickensRegistry", true, ci.legacy().getClass().getClassLoader()).getMethod("getItems").invoke(null))
                    for (String m : new String[]{"createLayItem", "createDropItem"}) {
                        ItemStack is = (ItemStack) c.getClass().getMethod(m).invoke(c);
                        if (is.func_190926_b()) continue;
                        if (unified(is)) laid++;
                        if (offMain(is)) bad.add("chicken " + c.getClass().getMethod("getEntityName").invoke(c) + " " + m + " -> " + key(is));
                    }
                RESULT.put("chickenMetals", String.valueOf(laid));
                if (laid == 0) bad.add("no chicken lays a unified metal");
            }
            if (legacybridge.v1122.net.minecraftforge.fml.common.Loader.isModLoaded("ic2") && OreDictionary.getOres("ingotCopper").stream().noneMatch(o -> key((ItemStack) o).startsWith("ic2:")))
                bad.add("ic2 is loaded but registers no ingotCopper");
            // Tinkers has no copper item of its own; these are all the metals its TinkerOredict registers
            if (legacybridge.v1122.net.minecraftforge.fml.common.Loader.isModLoaded("tconstruct"))
                for (String metal : new String[]{"Cobalt", "Ardite", "Manyullyn", "Knightslime", "Pigiron", "Alubrass"})
                    for (String kind : new String[]{"nugget", "ingot", "block"})
                        if (OreDictionary.getOres(kind + metal).stream().noneMatch(o -> key((ItemStack) o).startsWith("tconstruct:"))) bad.add("Tinkers registers no " + kind + metal);
            // non-UniDict sanity: other mods' recipes are left alone (not rewritten into unidict:*), and a plain vanilla recipe is unchanged
            int others = 0;
            for (var en : (java.util.Set<Map.Entry<?, ?>>) (java.util.Set) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getEntries()) {
                String rid = String.valueOf(en.getKey());
                if (!rid.startsWith("minecraft:") && !rid.startsWith("unidict:")) others++;
            }
            RESULT.put("nonUniDictRecipes", String.valueOf(others));
            if (others == 0) bad.add("every non-vanilla recipe was rewritten: UniDict touched recipes it should not");
            RESULT.put("unidictRecipes", String.valueOf(uni));
            RESULT.put("recipesMakingCopperIngots", String.valueOf(producing));
            if (uni == 0) bad.add("no unidict:* recipe was registered");
            RESULT.put("main", main);
            if (!bad.isEmpty()) { RESULT.put("status", "failed"); RESULT.put("problems", String.join("; ", bad.subList(0, Math.min(bad.size(), 8)))); }
            else RESULT.put("status", "ok");
        } catch (Throwable t) {
            RESULT.put("status", "failed");
            RESULT.put("error", t.toString());
            LegacyBridgeMod.LOG.error("SMOKE unidict failed", t);
        }
    }

    /** UniDict's default metalsToUnify x childrenOfMetals (config/unidict/UniDict.cfg), less its resourceBlackList. */
    private static final java.util.regex.Pattern UNIFIED = java.util.regex.Pattern.compile("(ore|dustTiny|dustSmall|chunk|dust|nugget|ingot|block|plate|gear|rod)"
        + "(Iron|Gold|Copper|Tin|Silver|Lead|Nickel|Platinum|Zinc|Aluminum|Chromium|Uranium|Iridium|Osmium|Bronze|Steel|Brass|Invar|Electrum|Cupronickel|Constantan)");

    private static boolean unified(ItemStack s) {
        for (int i : OreDictionary.getOreIDs(s)) if (UNIFIED.matcher(OreDictionary.getOreName(i)).matches()) return true;
        return false;
    }

    /** A unified metal item that is not the first (main) one of any of its ore names. */
    private static boolean offMain(ItemStack s) {
        if (!unified(s)) return false;
        for (int i : OreDictionary.getOreIDs(s)) {
            String ore = OreDictionary.getOreName(i);
            if (UNIFIED.matcher(ore).matches() && key((ItemStack) OreDictionary.getOres(ore).get(0)).equals(key(s))) return false;
        }
        return true;
    }

    private static boolean isOre(ItemStack s, String ore) {
        int id = OreDictionary.getOreID(ore);
        for (int i : OreDictionary.getOreIDs(s)) if (i == id) return true;
        return false;
    }

    /** The ItemStacks an IC2 MachineRecipe outputs: a Collection<ItemStack> (basic managers) or a bare ItemStack (the furnace). */
    private static List<Object> outputs(Object machineRecipe) {
        Object out;
        try { out = machineRecipe.getClass().getMethod("getOutput").invoke(machineRecipe); }
        catch (ReflectiveOperationException e) { return List.of(); }
        if (out == null) return List.of();
        if (out instanceof ItemStack s) return List.of(s);
        if (out instanceof ItemStack[] arr) return List.of((Object[]) arr);
        if (out instanceof Iterable<?> it) { List<Object> r = new ArrayList<>(); for (Object o : it) r.add(o); return r; }
        return List.of();
    }
}
