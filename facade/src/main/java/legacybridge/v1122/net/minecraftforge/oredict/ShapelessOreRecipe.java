// Started as a GENERATED STUB (tools/stubgen); a port of Forge 14.23.5's ShapelessOreRecipe.
package legacybridge.v1122.net.minecraftforge.oredict;

import legacybridge.v1122.net.minecraft.inventory.InventoryCrafting;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.item.crafting.Ingredient;
import legacybridge.v1122.net.minecraft.util.NonNullList;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.common.crafting.CraftingHelper;

/** Forge 1.12.2: a shapeless recipe whose ingredients are any Ingredient (ore names, items, stacks). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ShapelessOreRecipe extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry.Impl implements legacybridge.v1122.net.minecraft.item.crafting.IRecipe {
    protected ItemStack output = ItemStack.field_190927_a;
    protected NonNullList<Ingredient> input = NonNullList.func_191196_a();
    protected ResourceLocation group;
    protected boolean isSimple = true;

    public ShapelessOreRecipe(ResourceLocation group, legacybridge.v1122.net.minecraft.block.Block result, Object... recipe) { this(group, new ItemStack(result), recipe); }
    public ShapelessOreRecipe(ResourceLocation group, legacybridge.v1122.net.minecraft.item.Item result, Object... recipe) { this(group, new ItemStack(result), recipe); }
    public ShapelessOreRecipe(ResourceLocation group, NonNullList<Ingredient> input, ItemStack result) {
        this.group = group;
        this.output = result.func_77946_l();
        this.input = input;
        for (Ingredient i : input) this.isSimple &= i.isSimple();
    }
    public ShapelessOreRecipe(ResourceLocation group, ItemStack result, Object... recipe) {
        this.group = group;
        this.output = result.func_77946_l();
        for (Object in : recipe) {
            Ingredient ing = CraftingHelper.getIngredient(in);
            if (ing == null) {
                StringBuilder ret = new StringBuilder("Invalid shapeless ore recipe: ");
                for (Object tmp : recipe) ret.append(tmp).append(", ");
                throw new RuntimeException(ret.append(output).toString());
            }
            input.add(ing);
            this.isSimple &= ing.isSimple();
        }
    }

    /** getRecipeOutput */
    public ItemStack func_77571_b() { return output; }
    /** getCraftingResult */
    public ItemStack func_77572_b(InventoryCrafting inv) { return output.func_77946_l(); }

    /** matches: as many non-empty stacks as ingredients, each matched to its own (Forge's RecipeMatcher; RecipeItemHelper gave the same answer for simple ingredients) */
    public boolean func_77569_a(InventoryCrafting inv, legacybridge.v1122.net.minecraft.world.World world) {
        java.util.List<ItemStack> items = new java.util.ArrayList<>();
        for (int i = 0; i < inv.func_70302_i_(); ++i) {
            ItemStack st = inv.func_70301_a(i);
            if (!st.func_190926_b()) items.add(st);
        }
        return items.size() == input.size() && legacybridge.v1122.net.minecraftforge.common.util.RecipeMatcher.findMatches(items, input) != null;
    }

    /** getIngredients */
    public NonNullList func_192400_c() { return input; }
    /** getGroup */
    public String func_193358_e() { return group == null ? "" : group.toString(); }
    /** canFit */
    public boolean func_194133_a(int w, int h) { return w * h >= input.size(); }

    /** The "forge:ore_shapeless" JSON recipe type. */
    public static ShapelessOreRecipe factory(legacybridge.v1122.net.minecraftforge.common.crafting.JsonContext context, com.google.gson.JsonObject json) {
        String group = legacybridge.v1122.net.minecraft.util.JsonUtils.func_151219_a(json, "group", "");
        NonNullList<Ingredient> ings = NonNullList.func_191196_a();
        for (com.google.gson.JsonElement ele : legacybridge.v1122.net.minecraft.util.JsonUtils.func_151214_t(json, "ingredients")) ings.add(CraftingHelper.getIngredient(ele, context));
        if (ings.isEmpty()) throw new com.google.gson.JsonParseException("No ingredients for shapeless recipe");
        ItemStack result = CraftingHelper.getItemStack(legacybridge.v1122.net.minecraft.util.JsonUtils.func_152754_s(json, "result"), context);
        return new ShapelessOreRecipe(group.isEmpty() ? null : new ResourceLocation(group), ings, result);
    }
}
