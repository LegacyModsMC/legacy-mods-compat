package legacybridge.backend;

import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.item.crafting.IRecipe;
import legacybridge.v1122.net.minecraft.item.crafting.Ingredient;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries;
import legacybridge.v1122.net.minecraftforge.oredict.OreDictionary;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ProjectE works EMC out from recipes, but its mapper reads only the four standard recipe classes, so IC2's own (AdvRecipe) and its
 * machines were skipped. This hands them over through ProjectE's public conversion API, as an add-on mod would (2026-11-27).
 * ProjectE takes the cheapest route to an item. Vanilla outputs are left out: their values are ProjectE's own.
 * shortcut: no energy cost, no multi-output machines (centrifuge, ore washing), no Thaumcraft arcane recipes (their vis cost has no EMC); extend when players want those items valued.
 */
final class LegacyEmcRecipes {
    private LegacyEmcRecipes() {}

    /** One way to make something: each input is its alternatives, with the amount used of it. */
    record Conversion(ItemStack out, List<Map.Entry<List<ItemStack>, Integer>> in) {}

    private static final String[] MAPPED = {"ShapedRecipes", "ShapelessRecipes", "ShapedOreRecipe", "ShapelessOreRecipe", "RecipeShapelessKleinStar", "RecipeShapelessHidden"};
    private static final String[] IC2_MACHINES = {"macerator", "extractor", "compressor", "blockcutter", "blastfurnace", "metalformerExtruding", "metalformerCutting", "metalformerRolling"};
    private static boolean fed;

    /** Before ProjectE maps (its serverStarting). Once per game: ProjectE keeps what it is given. */
    static void feed() {
        var pe = loaderOf("projecte");
        if (fed || pe == null) return;
        fed = true;
        startingValues();
        try {
            Object proxy = Class.forName("moze_intel.projecte.api.ProjectEAPI", true, pe).getMethod("getConversionProxy").invoke(null);
            var add = Class.forName("moze_intel.projecte.api.proxy.IConversionProxy", true, pe).getMethod("addConversion", int.class, Object.class, Map.class);
            var all = conversions();
            for (var c : all) {
                var need = new LinkedHashMap<Object, Integer>();
                for (var in : c.in()) {
                    Object any = new Object(); // ProjectE's stand-in for "any one of these"
                    for (var alt : in.getKey()) {
                        var one = new LinkedHashMap<Object, Integer>();
                        one.put(alt, 1);
                        var left = alt.func_77973_b().hasContainerItem(alt) ? alt.func_77973_b().getContainerItem(alt) : ItemStack.field_190927_a;
                        if (!left.func_190926_b()) one.put(plain(left), -1); // the bucket comes back
                        add.invoke(proxy, 1, any, one);
                    }
                    need.put(any, in.getValue());
                }
                add.invoke(proxy, c.out().func_190916_E(), plain(c.out()), need);
            }
            LegacyBridgeMod.LOG.info("gave ProjectE {} recipes its own mapper cannot read", all.size());
        } catch (ReflectiveOperationException | RuntimeException e) { LegacyBridgeMod.LOG.error("could not give ProjectE the other mods' recipes", e); }
    }

    /**
     * Raw materials no recipe makes get a starting value in a file of ProjectE's own config, as a player would add one (2026-11-27).
     * Written once: the player's edits stay. No value may make EMC from nothing: resin extracts to 3 rubber, which ProjectE
     * already values at 32 each; iridium ore is 9 shards at 1333, IC2's own figure (general.ini, uu-values, cobblestone = 1).
     */
    private static void startingValues() {
        if (loaderOf("ic2") == null) return;
        var file = legacybridge.facade.backend.Backend.Holder.get().configDir().resolve("ProjectE/customConversions/legacybridge.json");
        if (java.nio.file.Files.exists(file)) return;
        try {
            java.nio.file.Files.createDirectories(file.getParent());
            java.nio.file.Files.writeString(file, """
                    {
                      "comment": "Starting EMC for raw materials no recipe makes. Written once by Legacy Mods Compat: change the numbers as you like, or set one to 0 to take it out.",
                      "values": {
                        "before": {
                          "ic2:misc_resource|4": 96,
                          "ic2:misc_resource|1": 11997
                        }
                      }
                    }
                    """);
        } catch (java.io.IOException e) { LegacyBridgeMod.LOG.error("could not write {}", file, e); }
    }

    static List<Conversion> conversions() {
        var out = new ArrayList<Conversion>();
        for (Object o : ForgeRegistries.RECIPES.getValuesCollection()) {
            var r = (IRecipe) o;
            if (r.func_192399_d() || is(r.getClass(), MAPPED) || is(r.getClass(), "IArcaneRecipe")) continue;
            try {
                var in = new ArrayList<Map.Entry<List<ItemStack>, Integer>>();
                for (Object i : unwrap(r).func_192400_c()) if (i != Ingredient.field_193370_a) in.add(Map.entry(expand(List.of(((Ingredient) i).func_193365_a())), 1));
                add(out, r.func_77571_b(), in);
            } catch (ReflectiveOperationException | RuntimeException e) { LegacyBridgeMod.LOG.debug("no EMC from recipe {}", r.getRegistryName(), e); } // one mod's broken recipe must not lose the rest
        }
        var ic2 = loaderOf("ic2");
        if (ic2 != null) for (String machine : IC2_MACHINES) {
            try {
                Object manager = Class.forName("ic2.api.recipe.Recipes", true, ic2).getField(machine).get(null);
                var managerApi = Class.forName("ic2.api.recipe.IMachineRecipeManager", true, ic2);
                var recipeApi = Class.forName("ic2.api.recipe.MachineRecipe", true, ic2);
                var inputApi = Class.forName("ic2.api.recipe.IRecipeInput", true, ic2);
                for (Object r : (Iterable<?>) managerApi.getMethod("getRecipes").invoke(manager)) {
                    var made = (java.util.Collection<?>) recipeApi.getMethod("getOutput").invoke(r);
                    if (made.size() != 1 && !machine.equals("blastfurnace")) continue; // the blast furnace's second output is only slag
                    Object input = recipeApi.getMethod("getInput").invoke(r);
                    @SuppressWarnings("unchecked") var stacks = (List<ItemStack>) inputApi.getMethod("getInputs").invoke(input);
                    add(out, (ItemStack) made.iterator().next(), List.of(Map.entry(expand(stacks), (Integer) inputApi.getMethod("getAmount").invoke(input))));
                }
            } catch (ReflectiveOperationException | RuntimeException e) { LegacyBridgeMod.LOG.warn("no EMC from IC2's {} recipes", machine, e); }
        }
        return out;
    }

    /** A recipe that lists no inputs but hands out another recipe's very result wraps that one (GraviSuite's quantum chestplate): the wrapped one lists them. */
    private static IRecipe unwrap(IRecipe r) throws ReflectiveOperationException {
        if (r.func_192400_c().isEmpty()) for (var f : r.getClass().getDeclaredFields()) {
            if (!IRecipe.class.isAssignableFrom(f.getType()) || java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
            f.setAccessible(true);
            if (f.get(r) instanceof IRecipe inner && inner.func_77571_b() == r.func_77571_b()) return inner;
        }
        return r;
    }

    private static void add(List<Conversion> all, ItemStack out, List<Map.Entry<List<ItemStack>, Integer>> in) {
        in = in.stream().filter(i -> i.getKey().stream().noneMatch(LegacyEmcRecipes::comesBack)).toList();
        if (out == null || out.func_190926_b() || in.isEmpty() || in.stream().anyMatch(i -> i.getKey().isEmpty())) return; // an input nothing matches: not craftable
        if (String.valueOf(ForgeRegistries.ITEMS.getKey(out.func_77973_b())).startsWith("minecraft:")) return;
        all.add(new Conversion(out, in));
    }

    /** A tool that only wears (IC2's hammer and cutter) costs the recipe nothing. */
    private static boolean comesBack(ItemStack s) {
        var item = s.func_77973_b();
        return item.hasContainerItem(s) && item.getContainerItem(s).func_77973_b() == item;
    }

    /** "Any metadata" stacks as the real items, every stack as ProjectE values it. */
    private static List<ItemStack> expand(List<ItemStack> stacks) {
        var out = new ArrayList<ItemStack>();
        for (var s : stacks) {
            if (s == null || s.func_190926_b()) continue;
            var subs = s.func_77960_j() == 32767 && s.func_77973_b().func_77612_l() <= 0 ? LegacyContent.subItems(s.func_77973_b()) : List.<ItemStack>of();
            if (subs.isEmpty()) out.add(plain(s)); // a vanilla item lists none: ProjectE reads the wildcard itself
            else for (var sub : subs) out.add(plain(sub));
        }
        for (var s : List.copyOf(out)) for (int ore : OreDictionary.getOreIDs(s)) { // ProjectE bars dusts (ore doubling): price one as its ingot or gem, which IC2 macerates one to one
            String name = OreDictionary.getOreName(ore);
            if (name.startsWith("dust")) for (String solid : new String[]{"ingot", "gem"}) for (Object same : OreDictionary.getOres(solid + name.substring(4), false)) out.add(plain((ItemStack) same));
        }
        return out;
    }

    /** One of it; for an item that wears or drains, the unworn one, which is what ProjectE scales from. */
    private static ItemStack plain(ItemStack s) { return new ItemStack(s.func_77973_b(), 1, s.func_77973_b().func_77612_l() > 0 ? 0 : s.func_77960_j()); }

    /** Whether the class, or anything it extends or implements, has one of these simple names. */
    private static boolean is(Class<?> c, String... names) {
        if (c == null) return false;
        for (String n : names) if (c.getSimpleName().equals(n)) return true;
        for (var i : c.getInterfaces()) if (is(i, names)) return true;
        return is(c.getSuperclass(), names);
    }

    private static ClassLoader loaderOf(String mod) {
        for (Object o : ForgeRegistries.ITEMS.getValuesCollection()) {
            var key = String.valueOf(ForgeRegistries.ITEMS.getKey((legacybridge.v1122.net.minecraft.item.Item) o));
            if (key.startsWith(mod + ":")) return o.getClass().getClassLoader();
        }
        return null;
    }
}
