package legacybridge.backend;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.Identifier;

/** JEI shows the legacy recipes (D19). Only JEI loads this class, so the mod runs without JEI. */
@JeiPlugin
public final class LegacyJeiPlugin implements IModPlugin {
    @Override public Identifier getPluginUid() { return Identifier.fromNamespaceAndPath("legacybridge", "jei"); }

    /** Variants (legacy metadata, kept as custom model data) are different items to JEI; not for tools, whose metadata is wear. */
    @Override public void registerItemSubtypes(mezz.jei.api.registration.ISubtypeRegistration registration) {
        legacy = legacybridge.facade.jei.LegacyJei.load();
        int n = 0;
        for (var b : LegacyRegistration.bridgedItems()) {
            var interpreter = legacy.subtypes.get(b.legacy());
            if (interpreter != null) { // the mod's own rule (a chicken's kind, a tool part's material)
                registration.registerSubtypeInterpreter(b.modern(), (stack, context) -> java.util.Arrays.asList(stack.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA), subtype(interpreter, stack)));
                n++;
                continue;
            }
            if (b.legacy().func_77612_l() > 0) continue; // getMaxDamage: a tool
            if (LegacyContent.variants(b.legacy(), b.id().getNamespace(), b.id().getPath()).size() < 2) continue;
            registration.registerFromDataComponentTypes(b.modern(), net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA);
            n++;
        }
        LegacyBridgeMod.LOG.info("JEI: {} legacy items with variants", n);
    }

    private static String subtype(legacybridge.v1122.mezz.jei.api.ISubtypeRegistry.ISubtypeInterpreter interpreter, net.minecraft.world.item.ItemStack stack) {
        try {
            var l = LegacyStacks.toLegacy(stack);
            return l == null ? "" : interpreter.apply(l);
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.debug("JEI: a mod's subtype rule failed on {}", stack, e);
            return "";
        }
    }

    /** The legacy mods' own JEI 4.x plugins (@JEIPlugin), run once per JEI start; their categories by legacy uid. */
    private static legacybridge.facade.jei.LegacyJei legacy;
    private static final java.util.Map<String, LegacyJeiCategory> categories = new java.util.LinkedHashMap<>();

    @Override public void registerCategories(mezz.jei.api.registration.IRecipeCategoryRegistration registration) {
        categories.clear();
        for (var c : legacy.categories.values()) {
            try {
                categories.put(c.getUid(), new LegacyJeiCategory(c));
            } catch (RuntimeException | LinkageError e) {
                LegacyBridgeMod.LOG.error("JEI: legacy category {} skipped", c.getUid(), e);
            }
        }
        if (!categories.isEmpty()) registration.addRecipeCategories(categories.values().toArray(new LegacyJeiCategory[0]));
        LegacyBridgeMod.LOG.info("JEI: {} legacy plugins, {} categories: {}", legacy.plugins.size(), categories.size(), categories.keySet());
    }

    @Override public void registerRecipes(IRecipeRegistration registration) {
        var recipes = LegacyJeiRecipes.crafting();
        registration.addRecipes(RecipeTypes.CRAFTING, recipes);
        LegacyBridgeMod.LOG.info("JEI: {} legacy crafting recipes", recipes.size());
        if (legacy == null) return;
        var byCategory = new java.util.LinkedHashMap<LegacyJeiCategory, java.util.List<legacybridge.facade.jei.LegacyJei.Recipe>>();
        for (var r : legacy.recipes()) {
            var c = categories.get(r.category().getUid());
            if (c != null) byCategory.computeIfAbsent(c, k -> new java.util.ArrayList<>()).add(r);
        }
        byCategory.forEach((c, rs) -> registration.addRecipes(c.type, rs));
        LegacyBridgeMod.LOG.info("JEI: legacy plugin recipes per category {} ({} not placed: no handler or a category no legacy plugin has)",
                byCategory.entrySet().stream().map(e -> e.getKey().legacy.getUid() + "=" + e.getValue().size()).toList(), legacy.unplaced);
    }

    /** Dev aid (showcase): the legacy "+" for a crafting recipe in the open legacy window; null when it transferred. */
    static Object showcaseCraftingTransfer(java.util.List<java.util.List<net.minecraft.world.item.ItemStack>> inputs, net.minecraft.world.item.ItemStack output) {
        if (legacy == null || legacy.transferHandlers.get("minecraft.crafting") == null) return "no handlers";
        return LegacyJeiTransfer.run(legacy.transferHandlers.get("minecraft.crafting"), LegacyJeiTransfer.craftingLayout(inputs, java.util.List.of(output)),
                net.minecraft.client.Minecraft.getInstance().player, false, true);
    }

    /** The legacy plugins' recipe transfer handlers ("+"), for bridged windows. */
    @Override public void registerRecipeTransferHandlers(mezz.jei.api.registration.IRecipeTransferRegistration registration) {
        if (legacy == null) return;
        for (var e : legacy.transferHandlers.entrySet()) {
            var category = categories.get(e.getKey());
            if (category != null) registration.addRecipeTransferHandler(new LegacyJeiTransfer<>(category.type, e.getValue(), registration.getTransferHelper()), category.type);
            else if (e.getKey().equals("minecraft.crafting"))
                registration.addRecipeTransferHandler(new LegacyJeiTransfer<>(mezz.jei.api.constants.RecipeTypes.CRAFTING, e.getValue(), registration.getTransferHelper()), mezz.jei.api.constants.RecipeTypes.CRAFTING);
            else LegacyBridgeMod.LOG.info("JEI: legacy transfer handlers for {} have no category", e.getKey());
        }
    }

    @Override public void registerRecipeCatalysts(mezz.jei.api.registration.IRecipeCatalystRegistration registration) {
        if (legacy == null) return;
        legacy.catalysts.forEach((uid, items) -> {
            var c = categories.get(uid);
            if (c == null) return;
            for (Object i : items) {
                var stack = LegacyJeiCategory.modern(i);
                if (!stack.isEmpty()) registration.addCraftingStation(c.type, stack);
            }
        });
    }

    private static mezz.jei.api.runtime.IJeiRuntime runtime;

    @Override public void onRuntimeAvailable(mezz.jei.api.runtime.IJeiRuntime rt) {
        runtime = rt;
        if (legacy == null) return;
        // shortcut: hidden items only; fluids stay in the list, convert FluidStack here when a mod's hidden fluid matters
        var hidden = legacy.hidden.stream().map(LegacyJeiCategory::modern).filter(s -> !s.isEmpty()).toList();
        if (!hidden.isEmpty()) rt.getIngredientManager().removeIngredientsAtRuntime(mezz.jei.api.constants.VanillaTypes.ITEM_STACK, hidden);
        LegacyBridgeMod.LOG.info("JEI: legacy plugins hide {} items: {}", hidden.size(), hidden);
        // JEI 4's runtime as the legacy plugins use it: open categories by uid (IC2's "recipes" buttons in its machine windows).
        legacybridge.v1122.mezz.jei.api.IJeiRuntime legacyRuntime = () -> new legacybridge.v1122.mezz.jei.api.IRecipesGui() {
            @Override public void showCategories(java.util.List<String> uids) { LegacyJeiPlugin.showCategories(uids); }
            @Override public <V> void show(legacybridge.v1122.mezz.jei.api.recipe.IFocus<V> focus) { // shortcut: items only
                if (focus.getValue() instanceof legacybridge.v1122.net.minecraft.item.ItemStack s && !LegacyJeiCategory.modern(s).isEmpty())
                    showRecipes(focus.getMode() == legacybridge.v1122.mezz.jei.api.recipe.IFocus.Mode.INPUT ? mezz.jei.api.recipe.RecipeIngredientRole.INPUT : mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT, LegacyJeiCategory.modern(s));
            }
        };
        for (var p : legacy.plugins) legacy.step(p, "onRuntimeAvailable", () -> p.onRuntimeAvailable(legacyRuntime));
    }

    /** Opens JEI on the given legacy categories; false if none is known. */
    static java.util.Set<String> uids() { return categories.keySet(); }

    static boolean showCategories(java.util.List<String> legacyUids) {
        java.util.List<mezz.jei.api.recipe.types.IRecipeType<?>> types = legacyUids.stream().map(categories::get)
                .filter(java.util.Objects::nonNull).<mezz.jei.api.recipe.types.IRecipeType<?>>map(c -> c.type).toList();
        if (runtime == null || types.isEmpty()) return false;
        runtime.getRecipesGui().showTypes(types);
        return true;
    }

    /** Test aid (multiplayer test): how many recipes JEI lists per legacy category, and the legacy crafting displays; null before JEI's runtime. */
    static java.util.Map<String, Long> recipeCounts() {
        if (runtime == null) return null;
        var counts = new java.util.TreeMap<String, Long>();
        categories.forEach((uid, c) -> counts.put(uid, runtime.getRecipeManager().createRecipeLookup(c.type).get().count()));
        counts.put("crafting (legacy)", runtime.getRecipeManager().createRecipeLookup(RecipeTypes.CRAFTING).get().filter(r -> r.id().identifier().getNamespace().equals("legacybridge")).count());
        return counts;
    }

    /** Test aid (multiplayer test): the items of an ore dictionary name JEI's list shows. */
    static java.util.List<String> shown(String ore) {
        if (runtime == null) return null;
        var all = runtime.getIngredientManager().getAllItemStacks();
        return ((java.util.List<?>) legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.getOres(ore)).stream().map(LegacyJeiCategory::modern)
                .filter(s -> all.stream().anyMatch(a -> net.minecraft.world.item.ItemStack.isSameItemSameComponents(a, s))).map(LegacySmokeRecipes::stackName).toList();
    }

    /** Test aid (multiplayer test): how many entries JEI's list has for each item (a mod's variants are one each). */
    static java.util.Map<String, Long> listed(String... items) {
        if (runtime == null) return null;
        var out = new java.util.TreeMap<String, Long>();
        var all = runtime.getIngredientManager().getAllItemStacks();
        for (String id : items) out.put(id, all.stream().filter(s -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals(id)).count());
        return out;
    }

    /** Dev aid (showcase): open JEI's recipes for an output. */
    static boolean showRecipesFor(net.minecraft.world.item.ItemStack output) { return showRecipes(mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT, output); }
    private static boolean showRecipes(mezz.jei.api.recipe.RecipeIngredientRole role, net.minecraft.world.item.ItemStack stack) {
        if (runtime == null) return false;
        runtime.getRecipesGui().show(runtime.getJeiHelpers().getFocusFactory()
                .createFocus(role, mezz.jei.api.constants.VanillaTypes.ITEM_STACK, stack));
        return true;
    }
}
