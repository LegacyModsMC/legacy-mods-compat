package legacybridge.v1122.net.minecraft.item.crafting;

import legacybridge.v1122.net.minecraft.inventory.InventoryCrafting;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.util.NonNullList;

/** Vanilla 1.12.2's shaped recipe (Forge: an IShapedRecipe): a pattern anywhere in the grid, mirrored or not. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ShapedRecipes extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry.Impl implements legacybridge.v1122.net.minecraftforge.common.crafting.IShapedRecipe {
    public final int field_77576_b;                      // recipeWidth
    public final int field_77577_c;                      // recipeHeight
    public final NonNullList<Ingredient> field_77574_d;  // recipeItems
    private final ItemStack field_77575_e;               // recipeOutput
    private final String field_194137_e;                 // group

    public ShapedRecipes(String group, int width, int height, NonNullList<Ingredient> ingredients, ItemStack result) {
        this.field_194137_e = group;
        this.field_77576_b = width;
        this.field_77577_c = height;
        this.field_77574_d = ingredients;
        this.field_77575_e = result;
    }

    /** getGroup */
    public String func_193358_e() { return field_194137_e; }
    /** getRecipeOutput */
    public ItemStack func_77571_b() { return field_77575_e; }
    /** getIngredients */
    public NonNullList func_192400_c() { return field_77574_d; }
    /** canFit */
    public boolean func_194133_a(int width, int height) { return width >= field_77576_b && height >= field_77577_c; }

    /** matches: at every offset, mirrored first */
    public boolean func_77569_a(InventoryCrafting inv, legacybridge.v1122.net.minecraft.world.World world) {
        for (int i = 0; i <= inv.func_174922_i() - field_77576_b; i++)
            for (int j = 0; j <= inv.func_174923_h() - field_77577_c; j++) {
                if (func_77573_a(inv, i, j, true)) return true;
                if (func_77573_a(inv, i, j, false)) return true;
            }
        return false;
    }

    /** checkMatch: every grid cell against the pattern placed at (x, y); outside it, only empty cells. */
    private boolean func_77573_a(InventoryCrafting inv, int x, int y, boolean mirror) {
        for (int i = 0; i < inv.func_174922_i(); i++)
            for (int j = 0; j < inv.func_174923_h(); j++) {
                int k = i - x, l = j - y;
                Ingredient ing = Ingredient.field_193370_a;
                if (k >= 0 && l >= 0 && k < field_77576_b && l < field_77577_c)
                    ing = field_77574_d.get(mirror ? field_77576_b - k - 1 + l * field_77576_b : k + l * field_77576_b);
                if (!ing.apply(inv.func_70463_b(i, j))) return false;
            }
        return true;
    }

    /** getCraftingResult */
    public ItemStack func_77572_b(InventoryCrafting inv) { return func_77571_b().func_77946_l(); }
    /** getWidth / getHeight */
    public int func_192403_f() { return field_77576_b; }
    public int func_192404_g() { return field_77577_c; }
    @Override public int getRecipeWidth() { return field_77576_b; }
    @Override public int getRecipeHeight() { return field_77577_c; }
}
