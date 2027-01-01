package legacybridge.v1122.net.minecraftforge.common.crafting;

import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.item.crafting.Ingredient;
import java.util.Collection;

/** Forge 1.12.2: any of several ingredients (a JSON ingredient array with non-vanilla parts). */
public class CompoundIngredient extends Ingredient {
    private final Collection<Ingredient> children;
    private ItemStack[] stacks;
    private it.unimi.dsi.fastutil.ints.IntList itemIds;
    private final boolean isSimple;

    protected CompoundIngredient(Collection<Ingredient> children) {
        super(0);
        this.children = children;
        boolean simple = true;
        for (Ingredient child : children) simple &= child.isSimple();
        this.isSimple = simple;
    }

    @Override
    public ItemStack[] func_193365_a() {
        if (stacks == null) {
            java.util.List<ItemStack> all = new java.util.ArrayList<>();
            for (Ingredient child : children) java.util.Collections.addAll(all, child.func_193365_a());
            stacks = all.toArray(new ItemStack[0]);
        }
        return stacks;
    }

    @Override
    public it.unimi.dsi.fastutil.ints.IntList func_194139_b() {
        if (itemIds == null) {
            var set = new it.unimi.dsi.fastutil.ints.IntOpenHashSet();
            for (Ingredient child : children) set.addAll(child.func_194139_b());
            itemIds = new it.unimi.dsi.fastutil.ints.IntArrayList(set);
            itemIds.sort(it.unimi.dsi.fastutil.ints.IntComparators.NATURAL_COMPARATOR);
        }
        return itemIds;
    }

    @Override
    public boolean apply(ItemStack target) {
        if (target == null) return false;
        for (Ingredient child : children) if (child.apply(target)) return true;
        return false;
    }

    @Override protected void invalidate() { itemIds = null; stacks = null; }
    @Override public boolean isSimple() { return isSimple; }
    public Collection<Ingredient> getChildren() { return children; }
}
