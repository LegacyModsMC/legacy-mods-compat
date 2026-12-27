// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics. Vanilla's own recipes come from the vanilla table (VanillaContent, D13).
package legacybridge.v1122.net.minecraft.item.crafting;

import legacybridge.v1122.net.minecraft.item.ItemStack;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FurnaceRecipes {
    private static final FurnaceRecipes field_77606_a = new FurnaceRecipes(); // SMELTING_BASE
    static { legacybridge.facade.vanilla.VanillaContent.bootstrap(); }
    private final java.util.Map<ItemStack, ItemStack> field_77604_b = new java.util.LinkedHashMap<>(); // smeltingList
    private final java.util.Map<ItemStack, Float> field_77605_c = new java.util.LinkedHashMap<>();      // experienceList

    /** instance */
    public static FurnaceRecipes func_77602_a() { return field_77606_a; }

    /** addSmeltingRecipe: a second recipe for the same input is ignored, as 1.12.2. */
    public void func_151394_a(ItemStack input, ItemStack output, float xp) {
        if (func_151395_a(input) != ItemStack.field_190927_a) {
            org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").info("Ignored smelting recipe with conflicting input: {} = {}", input, output);
            return;
        }
        field_77604_b.put(input, output);
        field_77605_c.put(output, xp);
    }
    /** addSmelting(Item): any metadata of the item, as 1.12.2 */
    public void func_151396_a(legacybridge.v1122.net.minecraft.item.Item input, ItemStack output, float xp) { func_151394_a(new ItemStack(input, 1, 32767), output, xp); }
    /** getSmeltingResult: EMPTY when none */
    public ItemStack func_151395_a(ItemStack stack) {
        for (var e : field_77604_b.entrySet()) if (func_151397_a(stack, e.getKey())) return e.getValue();
        return ItemStack.field_190927_a;
    }
    /** compareItemStacks: same item, and same metadata unless the recipe's is the wildcard 32767 */
    private boolean func_151397_a(ItemStack stack, ItemStack recipe) {
        return recipe.func_77973_b() == stack.func_77973_b() && (recipe.func_77960_j() == 32767 || recipe.func_77960_j() == stack.func_77960_j());
    }
    /** getSmeltingList */
    public java.util.Map func_77599_b() { return field_77604_b; }
    // shortcut: no Forge Item.getSmeltingExperience hook (not in the facade); add it if a mod overrides it.
    /** getSmeltingExperience */
    public float func_151398_b(ItemStack stack) {
        for (var e : field_77605_c.entrySet()) if (func_151397_a(stack, e.getKey())) return e.getValue();
        return 0F;
    }
    protected FurnaceRecipes() {}
    // ---- added by tools/stubgen --merge
    /** addSmeltingRecipeForBlock */
    public void func_151393_a(legacybridge.v1122.net.minecraft.block.Block block, ItemStack output, float xp) { func_151396_a(legacybridge.v1122.net.minecraft.item.Item.func_150898_a(block), output, xp); }
}
