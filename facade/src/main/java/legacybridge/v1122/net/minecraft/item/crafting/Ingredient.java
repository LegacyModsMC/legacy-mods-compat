// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (vanilla + Forge 14.23.5's patches).
package legacybridge.v1122.net.minecraft.item.crafting;

import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemStack;

/** A recipe slot's test: any of its stacks (same item, same metadata unless the stack's is the wildcard 32767). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Ingredient implements com.google.common.base.Predicate<ItemStack> {
    /** Forge: every ingredient, so invalidateAll can drop cached packed ids. */
    private static final java.util.Set<Ingredient> INSTANCES = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    /** EMPTY: matches only an empty stack. */
    public static final Ingredient field_193370_a = new Ingredient(new ItemStack[0]) {
        @Override public boolean apply(ItemStack stack) { return stack.func_190926_b(); }
    };
    private final ItemStack[] field_193371_b; // matchingStacks
    private it.unimi.dsi.fastutil.ints.IntList field_194140_c; // matchingStacksPacked
    private final boolean isSimple;

    protected Ingredient(ItemStack... stacks) {
        this.field_193371_b = stacks;
        boolean simple = true;
        for (ItemStack st : stacks) simple &= !st.func_77973_b().func_77645_m();
        this.isSimple = simple;
        synchronized (INSTANCES) { INSTANCES.add(this); }
    }
    /** Forge: a subclass that computes its stacks itself (never "simple"). */
    protected Ingredient(int size) {
        this.field_193371_b = new ItemStack[size];
        this.isSimple = false;
        synchronized (INSTANCES) { INSTANCES.add(this); }
    }

    /** getMatchingStacks */
    public ItemStack[] func_193365_a() { return field_193371_b; }

    public boolean apply(ItemStack stack) {
        if (stack == null) return false;
        for (ItemStack st : field_193371_b) {
            if (st != null && st.func_77973_b() == stack.func_77973_b()) {
                int meta = st.func_77960_j();
                if (meta == 32767 || meta == stack.func_77960_j()) return true;
            }
        }
        return false;
    }

    /** getValidItemStacksPacked: RecipeItemHelper.pack of each matching stack, sorted. */
    public it.unimi.dsi.fastutil.ints.IntList func_194139_b() {
        if (field_194140_c == null) {
            ItemStack[] stacks = func_193365_a();
            var packed = new it.unimi.dsi.fastutil.ints.IntArrayList(stacks.length);
            for (ItemStack st : stacks) packed.add(legacybridge.v1122.net.minecraft.client.util.RecipeItemHelper.func_194113_b(st));
            packed.sort(it.unimi.dsi.fastutil.ints.IntComparators.NATURAL_COMPARATOR);
            field_194140_c = packed;
        }
        return field_194140_c;
    }

    /** Forge: drop cached packed ids (after ids change). */
    public static void invalidateAll() {
        synchronized (INSTANCES) { for (Ingredient i : INSTANCES) if (i != null) i.invalidate(); }
    }
    protected void invalidate() { field_194140_c = null; }
    public boolean isSimple() { return isSimple; }

    /** fromItem: any metadata of the item. */
    public static Ingredient func_193367_a(Item item) { return func_193369_a(new ItemStack(item, 1, 32767)); }
    /** fromItems: metadata 0 of each item. */
    public static Ingredient func_193368_a(Item... items) {
        ItemStack[] stacks = new ItemStack[items.length];
        for (int i = 0; i < items.length; i++) stacks[i] = new ItemStack(items[i]);
        return func_193369_a(stacks);
    }
    /** fromStacks: EMPTY when every stack is empty. */
    public static Ingredient func_193369_a(ItemStack... stacks) {
        for (ItemStack st : stacks) if (!st.func_190926_b()) return new Ingredient(stacks);
        return field_193370_a;
    }
    /** Forge: one ingredient with every part's stacks. */
    public static Ingredient merge(java.util.Collection<Ingredient> parts) {
        java.util.List<ItemStack> all = new java.util.ArrayList<>();
        for (Ingredient p : parts) java.util.Collections.addAll(all, p.field_193371_b);
        return new Ingredient(all.toArray(new ItemStack[0]));
    }
}
