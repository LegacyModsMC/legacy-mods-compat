package legacybridge.v1122.net.minecraftforge.oredict;

import legacybridge.v1122.net.minecraft.item.ItemStack;

/** Forge 1.12.2: any stack registered under an ore dictionary name (the live list, so later registrations count). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class OreIngredient extends legacybridge.v1122.net.minecraft.item.crafting.Ingredient {
    /** UniDict's coremod added this field; its Util reads the name from it (here via toString, no coremod runs). */
    public final String oreName;
    private final legacybridge.v1122.net.minecraft.util.NonNullList<ItemStack> ores;
    private it.unimi.dsi.fastutil.ints.IntList itemIds;
    private ItemStack[] array;
    private int lastSizeA = -1, lastSizeL = -1;

    public OreIngredient(String ore) {
        super(0);
        oreName = ore;
        ores = OreDictionary.getOres(ore);
    }

    /** UniDict's coremod rewrites Util.getOreNameFromIngredient to read oreName; the original returns toString(). */
    @Override public String toString() { return oreName; }

    /** The ore's stacks, a wildcard one as its item's sub-items. */
    @Override
    public ItemStack[] func_193365_a() {
        if (array == null || lastSizeA != ores.size()) {
            java.util.List<ItemStack> lst = new java.util.ArrayList<>();
            for (ItemStack st : ores) {
                if (st.func_77960_j() != OreDictionary.WILDCARD_VALUE) lst.add(st);
                else lst.addAll(subItems(st));
            }
            array = lst.toArray(new ItemStack[0]);
            lastSizeA = ores.size();
        }
        return array;
    }

    @Override
    public it.unimi.dsi.fastutil.ints.IntList func_194139_b() {
        if (itemIds == null || lastSizeL != ores.size()) {
            itemIds = new it.unimi.dsi.fastutil.ints.IntArrayList(ores.size());
            for (ItemStack st : func_193365_a()) itemIds.add(legacybridge.v1122.net.minecraft.client.util.RecipeItemHelper.func_194113_b(st));
            itemIds.sort(it.unimi.dsi.fastutil.ints.IntComparators.NATURAL_COMPARATOR);
            lastSizeL = ores.size();
        }
        return itemIds;
    }

    /** Forge used getSubItems(CreativeTabs.SEARCH): the item's own tab stands for SEARCH (a 1.12.2 item is in SEARCH exactly when it has a tab). */
    private static java.util.List<ItemStack> subItems(ItemStack wildcard) {
        legacybridge.v1122.net.minecraft.util.NonNullList<ItemStack> lst = legacybridge.v1122.net.minecraft.util.NonNullList.func_191196_a();
        var item = wildcard.func_77973_b();
        item.func_150895_a(item.func_77640_w(), lst);
        // shortcut: an item without a tab (the facade's vanilla items) keeps its wildcard stack; recipe viewers expand it (LegacyJeiRecipes). Upgrade when vanilla items get their 1.12.2 tabs and sub-items.
        return lst.isEmpty() ? java.util.List.of(wildcard) : lst;
    }

    @Override
    public boolean apply(ItemStack input) {
        if (input == null) return false;
        for (ItemStack target : ores) if (OreDictionary.itemMatches(target, input, false)) return true;
        return false;
    }

    @Override protected void invalidate() { itemIds = null; array = null; }
    @Override public boolean isSimple() { return true; }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.item.ItemStack[] a() {
        legacybridge.facade.Stub.hit("OreIngredient.a()[Lnet/minecraft/item/ItemStack;");
        return null;
    }
    public it.unimi.dsi.fastutil.ints.IntList b() {
        legacybridge.facade.Stub.hit("OreIngredient.b()Lit/unimi/dsi/fastutil/ints/IntList;");
        return null;
    }
    public boolean a(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        legacybridge.facade.Stub.hit("OreIngredient.a(Lnet/minecraft/item/ItemStack;)Z");
        return false;
    }
}
