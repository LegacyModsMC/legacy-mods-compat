// Started as a GENERATED STUB (tools/stubgen); a port of Forge 14.23.5's ShapedOreRecipe.
package legacybridge.v1122.net.minecraftforge.oredict;

import legacybridge.v1122.net.minecraft.inventory.InventoryCrafting;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.item.crafting.Ingredient;
import legacybridge.v1122.net.minecraft.util.NonNullList;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.common.crafting.CraftingHelper;
import legacybridge.v1122.net.minecraft.util.JsonUtils;
import com.google.gson.JsonSyntaxException;

/** Forge 1.12.2: a shaped recipe whose slots are any Ingredient (ore names, items, stacks), mirrored unless told not to. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ShapedOreRecipe extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry.Impl implements legacybridge.v1122.net.minecraftforge.common.crafting.IShapedRecipe {
    public static final int MAX_CRAFT_GRID_WIDTH = 3;
    public static final int MAX_CRAFT_GRID_HEIGHT = 3;

    protected ItemStack output = ItemStack.field_190927_a;
    protected NonNullList<Ingredient> input = null;
    protected int width = 0;
    protected int height = 0;
    protected boolean mirrored = true;
    protected ResourceLocation group;

    public ShapedOreRecipe(ResourceLocation group, legacybridge.v1122.net.minecraft.block.Block result, Object... recipe) { this(group, new ItemStack(result), recipe); }
    public ShapedOreRecipe(ResourceLocation group, legacybridge.v1122.net.minecraft.item.Item result, Object... recipe) { this(group, new ItemStack(result), recipe); }
    public ShapedOreRecipe(ResourceLocation group, ItemStack result, Object... recipe) { this(group, result, CraftingHelper.parseShaped(recipe)); }
    public ShapedOreRecipe(ResourceLocation group, ItemStack result, CraftingHelper.ShapedPrimer primer) {
        this.group = group;
        this.output = result.func_77946_l();
        this.width = primer.width;
        this.height = primer.height;
        this.input = primer.input;
        this.mirrored = primer.mirrored;
    }

    /** getCraftingResult */
    public ItemStack func_77572_b(InventoryCrafting inv) { return output.func_77946_l(); }
    /** getRecipeOutput */
    public ItemStack func_77571_b() { return output; }

    /** matches: the pattern at any offset, plain or (if allowed) mirrored */
    public boolean func_77569_a(InventoryCrafting inv, legacybridge.v1122.net.minecraft.world.World world) {
        for (int x = 0; x <= inv.func_174922_i() - width; x++)
            for (int y = 0; y <= inv.func_174923_h() - height; ++y) {
                if (checkMatch(inv, x, y, false)) return true;
                if (mirrored && checkMatch(inv, x, y, true)) return true;
            }
        return false;
    }

    /** Every grid cell against the pattern placed at (startX, startY); outside it, only empty cells. */
    protected boolean checkMatch(InventoryCrafting inv, int startX, int startY, boolean mirror) {
        for (int x = 0; x < inv.func_174922_i(); x++)
            for (int y = 0; y < inv.func_174923_h(); y++) {
                int subX = x - startX, subY = y - startY;
                Ingredient target = Ingredient.field_193370_a;
                if (subX >= 0 && subY >= 0 && subX < width && subY < height)
                    target = input.get(mirror ? width - subX - 1 + subY * width : subX + subY * width);
                if (!target.apply(inv.func_70463_b(x, y))) return false;
            }
        return true;
    }

    public ShapedOreRecipe setMirrored(boolean mirror) { mirrored = mirror; return this; }
    /** getIngredients */
    public NonNullList func_192400_c() { return input; }
    @Deprecated public int getWidth() { return width; }
    @Override public int getRecipeWidth() { return width; }
    @Deprecated public int getHeight() { return height; }
    @Override public int getRecipeHeight() { return height; }
    /** getGroup */
    public String func_193358_e() { return group == null ? "" : group.toString(); }
    /** canFit */
    public boolean func_194133_a(int w, int h) { return w >= width && h >= height; }

    /** The "forge:ore_shaped" JSON recipe type. */
    public static ShapedOreRecipe factory(legacybridge.v1122.net.minecraftforge.common.crafting.JsonContext context, com.google.gson.JsonObject json) {
        String group = JsonUtils.func_151219_a(json, "group", "");
        java.util.Map<Character, Ingredient> ingMap = new java.util.HashMap<>();
        for (var entry : JsonUtils.func_152754_s(json, "key").entrySet()) {
            if (entry.getKey().length() != 1) throw new JsonSyntaxException("Invalid key entry: '" + entry.getKey() + "' is an invalid symbol (must be 1 character only).");
            if (" ".equals(entry.getKey())) throw new JsonSyntaxException("Invalid key entry: ' ' is a reserved symbol.");
            ingMap.put(entry.getKey().charAt(0), CraftingHelper.getIngredient(entry.getValue(), context));
        }
        ingMap.put(' ', Ingredient.field_193370_a);
        com.google.gson.JsonArray patternJ = JsonUtils.func_151214_t(json, "pattern");
        if (patternJ.size() == 0) throw new JsonSyntaxException("Invalid pattern: empty pattern not allowed");
        if (patternJ.size() > MAX_CRAFT_GRID_HEIGHT) throw new JsonSyntaxException("Invalid pattern: too many rows, " + MAX_CRAFT_GRID_HEIGHT + " is maximum");
        String[] pattern = new String[patternJ.size()];
        for (int x = 0; x < pattern.length; ++x) {
            String line = JsonUtils.func_151206_a(patternJ.get(x), "pattern[" + x + "]");
            if (line.length() > MAX_CRAFT_GRID_WIDTH) throw new JsonSyntaxException("Invalid pattern: too many columns, " + MAX_CRAFT_GRID_WIDTH + " is maximum");
            if (x > 0 && pattern[0].length() != line.length()) throw new JsonSyntaxException("Invalid pattern: each row must be the same width");
            pattern[x] = line;
        }
        CraftingHelper.ShapedPrimer primer = new CraftingHelper.ShapedPrimer();
        primer.width = pattern[0].length();
        primer.height = pattern.length;
        primer.mirrored = JsonUtils.func_151209_a(json, "mirrored", true);
        primer.input = NonNullList.func_191197_a(primer.width * primer.height, Ingredient.field_193370_a);
        java.util.Set<Character> keys = new java.util.HashSet<>(ingMap.keySet());
        keys.remove(' ');
        int x = 0;
        for (String line : pattern)
            for (char chr : line.toCharArray()) {
                Ingredient ing = ingMap.get(chr);
                if (ing == null) throw new JsonSyntaxException("Pattern references symbol '" + chr + "' but it's not defined in the key");
                primer.input.set(x++, ing);
                keys.remove(chr);
            }
        if (!keys.isEmpty()) throw new JsonSyntaxException("Key defines symbols that aren't used in pattern: " + keys);
        ItemStack result = CraftingHelper.getItemStack(JsonUtils.func_152754_s(json, "result"), context);
        return new ShapedOreRecipe(group.isEmpty() ? null : new ResourceLocation(group), result, primer);
    }
}
