package legacybridge.v1122.mezz.jei.startup;

import legacybridge.v1122.net.minecraft.item.ItemStack;

import java.util.*;

/**
 * JEI 4.x's stack helper (an internal class mods reached: IC2's transfer handlers cast getStackHelper() to it). Its
 * getMatchingItems finds, for each input of a recipe layout, an available stack that matches, as JEI 4 did.
 */
public class StackHelper implements legacybridge.v1122.mezz.jei.api.recipe.IStackHelper {
    public static class MatchingItemsResult {
        /** recipe input number (0.., inputs only, in slot order) -> key of the available stack */
        public final Map<Integer, Integer> matchingItems = new HashMap<>();
        /** recipe slot indexes with no available stack */
        public final List<Integer> missingItems = new ArrayList<>();
    }

    public MatchingItemsResult getMatchingItems(Map<Integer, ItemStack> availableItemStacks, Map<Integer, ? extends legacybridge.v1122.mezz.jei.api.gui.IGuiIngredient<ItemStack>> ingredientsMap) {
        var result = new MatchingItemsResult();
        Map<Integer, ItemStack> available = new LinkedHashMap<>();
        for (var e : availableItemStacks.entrySet()) if (e.getValue() != null && !e.getValue().func_190926_b()) available.put(e.getKey(), e.getValue().func_77946_l());
        int recipeSlotNumber = -1;
        for (Integer key : new TreeSet<>(ingredientsMap.keySet())) {
            var ingredient = ingredientsMap.get(key);
            if (!ingredient.isInput()) continue;
            recipeSlotNumber++;
            List<ItemStack> required = ingredient.getAllIngredients();
            if (required == null || required.isEmpty()) continue;
            Integer match = null;
            outer:
            for (var e : available.entrySet())
                for (ItemStack r : required)
                    if (r != null && matches(r, e.getValue())) { match = e.getKey(); break outer; }
            if (match == null) { result.missingItems.add(key); continue; }
            ItemStack s = available.get(match);
            s.func_190918_g(1);
            if (s.func_190926_b()) available.remove(match);
            result.matchingItems.put(recipeSlotNumber, match);
        }
        return result;
    }

    @Override public List<ItemStack> getSubtypes(ItemStack stack) {
        if (stack == null || stack.func_190926_b()) return List.of();
        if (stack.func_77960_j() != 32767 || !stack.func_77973_b().func_77614_k()) return List.of(stack);
        var all = legacybridge.v1122.net.minecraft.util.NonNullList.func_191196_a();
        stack.func_77973_b().func_150895_a(legacybridge.v1122.net.minecraft.creativetab.CreativeTabs.field_78027_g, all);
        List<ItemStack> out = new ArrayList<>();
        for (Object o : all) out.add((ItemStack) o);
        return out;
    }

    @Override public List<List<ItemStack>> expandRecipeItemStackInputs(List inputs) {
        List<List<ItemStack>> out = new ArrayList<>();
        for (Object o : inputs) out.add(stacks(o));
        return out;
    }

    private List<ItemStack> stacks(Object o) {
        if (o instanceof ItemStack s) return getSubtypes(s);
        if (o instanceof String ore) return stacks(legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.getOres(ore));
        if (o instanceof legacybridge.v1122.net.minecraft.item.crafting.Ingredient i) return stacks(Arrays.asList(i.func_193365_a()));
        List<ItemStack> out = new ArrayList<>();
        if (o instanceof Iterable<?> many) for (Object x : many) out.addAll(stacks(x));
        return out;
    }

    /** Same item, the same metadata (or the wildcard), and the required tag if it has one. */
    public static boolean matches(ItemStack required, ItemStack candidate) {
        if (required.func_190926_b() || candidate.func_190926_b() || required.func_77973_b() != candidate.func_77973_b()) return false;
        if (required.func_77960_j() != 32767 && required.func_77960_j() != candidate.func_77960_j()) return false;
        return required.func_77978_p() == null || ItemStack.func_77970_a(required, candidate);
    }
}
