// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (Forge-patched).
package legacybridge.v1122.net.minecraft.item.crafting;

import legacybridge.v1122.net.minecraft.inventory.InventoryCrafting;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.util.NonNullList;

/** Vanilla 1.12.2's shapeless recipe: each non-empty grid stack takes one ingredient, in any order. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ShapelessRecipes extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry.Impl implements IRecipe {
    private final ItemStack field_77580_a;               // recipeOutput
    public final NonNullList<Ingredient> field_77579_b;  // recipeItems
    private final String field_194138_c;                 // group

    public ShapelessRecipes(String group, ItemStack output, NonNullList<Ingredient> ingredients) {
        this.field_194138_c = group;
        this.field_77580_a = output;
        this.field_77579_b = ingredients;
    }

    /** getGroup */
    public String func_193358_e() { return field_194138_c; }
    /** getRecipeOutput */
    public ItemStack func_77571_b() { return field_77580_a; }
    /** getIngredients */
    public NonNullList func_192400_c() { return field_77579_b; }

    /** matches: as many non-empty stacks as ingredients, each matched to its own (Forge's RecipeMatcher; RecipeItemHelper gave the same answer for simple ingredients) */
    public boolean func_77569_a(InventoryCrafting inv, legacybridge.v1122.net.minecraft.world.World world) {
        java.util.List<ItemStack> inputs = new java.util.ArrayList<>();
        for (int i = 0; i < inv.func_174923_h(); i++)
            for (int j = 0; j < inv.func_174922_i(); j++) {
                ItemStack st = inv.func_70463_b(j, i);
                if (!st.func_190926_b()) inputs.add(st);
            }
        return inputs.size() == field_77579_b.size() && legacybridge.v1122.net.minecraftforge.common.util.RecipeMatcher.findMatches(inputs, field_77579_b) != null;
    }

    /** getCraftingResult */
    public ItemStack func_77572_b(InventoryCrafting inv) { return field_77580_a.func_77946_l(); }
    /** canFit */
    public boolean func_194133_a(int width, int height) { return width * height >= field_77579_b.size(); }
}
