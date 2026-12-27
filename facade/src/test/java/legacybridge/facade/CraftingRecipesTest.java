package legacybridge.facade;

import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.init.Items;
import legacybridge.v1122.net.minecraft.inventory.InventoryCrafting;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.item.crafting.IRecipe;
import legacybridge.v1122.net.minecraft.item.crafting.Ingredient;
import legacybridge.v1122.net.minecraft.util.NonNullList;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.common.crafting.CraftingHelper;
import legacybridge.v1122.net.minecraftforge.fml.common.Loader;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries;
import legacybridge.v1122.net.minecraftforge.oredict.OreIngredient;
import legacybridge.v1122.net.minecraftforge.oredict.ShapedOreRecipe;
import legacybridge.v1122.net.minecraftforge.oredict.ShapelessOreRecipe;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Forge 1.12.2's crafting API: Ingredient, OreIngredient, ShapedOreRecipe, ShapelessOreRecipe, CraftingHelper and recipe JSON files. */
class CraftingRecipesTest {
    static final ItemStack E = ItemStack.field_190927_a;

    /** A grid filled row by row ("null" = empty). */
    static InventoryCrafting grid(int w, int h, ItemStack... cells) {
        InventoryCrafting inv = new InventoryCrafting(null, w, h);
        for (int i = 0; i < cells.length; i++) inv.func_70299_a(i, cells[i] == null ? E : cells[i]);
        return inv;
    }
    static ItemStack stick() { return new ItemStack(Items.field_151055_y); }
    static ItemStack iron() { return new ItemStack(Items.field_151042_j); }
    static ItemStack planks(int meta) { return new ItemStack(Blocks.field_150344_f, 1, meta); }

    @Test
    void ingredients() {
        assertTrue(Ingredient.field_193370_a.apply(E));
        assertFalse(Ingredient.field_193370_a.apply(stick()));
        assertSame(Ingredient.field_193370_a, Ingredient.func_193369_a(E));
        Ingredient anyPlanks = Ingredient.func_193367_a(legacybridge.v1122.net.minecraft.item.Item.func_150898_a(Blocks.field_150344_f));
        assertTrue(anyPlanks.apply(planks(0)) && anyPlanks.apply(planks(5)));     // fromItem: any metadata
        Ingredient birch = Ingredient.func_193369_a(planks(2));
        assertTrue(birch.apply(planks(2)));
        assertFalse(birch.apply(planks(1)));
        assertFalse(birch.apply(null));
        Ingredient both = Ingredient.merge(java.util.List.of(birch, Ingredient.func_193369_a(iron())));
        assertTrue(both.apply(iron()) && both.apply(planks(2)) && !both.apply(stick()));

        OreIngredient sticks = new OreIngredient("stickWood");                  // vanilla ore entry (Forge's)
        assertTrue(sticks.apply(stick()));
        assertFalse(sticks.apply(iron()));
        assertTrue(sticks.isSimple());
        assertTrue(sticks.func_193365_a().length > 0);
        OreIngredient late = new OreIngredient("testLateOre");
        assertFalse(late.apply(iron()));
        legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.registerOre("testLateOre", iron());
        assertTrue(late.apply(iron()));                                          // the live ore list
        assertEquals(1, late.func_193365_a().length);

        assertInstanceOf(OreIngredient.class, CraftingHelper.getIngredient("plankWood"));
        assertTrue(CraftingHelper.getIngredient(Blocks.field_150344_f).apply(planks(3))); // a Block: any metadata
        assertTrue(CraftingHelper.getIngredient(Items.field_151055_y).apply(stick()));
        assertNull(CraftingHelper.getIngredient(42));
    }

    @Test
    void shapedOreRecipe() {
        // a BuildCraft-style gear: ore name and item, the varargs "rows, char, ingredient" form
        ItemStack out = new ItemStack(Items.field_151045_i, 2);
        ShapedOreRecipe gear = new ShapedOreRecipe(null, out, " o ", "oio", " o ", 'o', "stickWood", 'i', Items.field_151042_j);
        assertEquals(3, gear.getRecipeWidth());
        assertEquals(3, gear.getRecipeHeight());
        assertEquals(9, gear.func_192400_c().size());
        assertTrue(gear.func_77569_a(grid(3, 3, null, stick(), null, stick(), iron(), stick(), null, stick(), null), null));
        assertFalse(gear.func_77569_a(grid(3, 3, null, stick(), null, stick(), stick(), stick(), null, stick(), null), null));
        assertFalse(gear.func_77569_a(grid(3, 3, null, stick(), null, stick(), iron(), stick(), null, null, null), null));
        ItemStack made = gear.func_77572_b(grid(3, 3));
        assertEquals(2, made.func_190916_E());
        assertNotSame(gear.func_77571_b(), made);
        assertTrue(gear.func_194133_a(3, 3));
        assertFalse(gear.func_194133_a(2, 3));

        // a 2x2 pattern anywhere in a 3x3 grid; mirrored by default, not when told so
        ShapedOreRecipe corner = new ShapedOreRecipe(null, out, new String[]{"si", "s "}, 's', stick(), 'i', iron());
        assertTrue(corner.func_77569_a(grid(3, 3, null, null, null, null, stick(), iron(), null, stick(), null), null)); // offset (1,1)
        InventoryCrafting mirroredGrid = grid(3, 3, iron(), stick(), null, null, stick(), null, null, null, null);
        assertTrue(corner.func_77569_a(mirroredGrid, null));
        corner.setMirrored(false);
        assertFalse(corner.func_77569_a(mirroredGrid, null));
        // leading Boolean = mirrored flag
        ShapedOreRecipe plain = new ShapedOreRecipe(null, out, false, "si", 's', stick(), 'i', iron());
        assertTrue(plain.func_77569_a(grid(2, 1, stick(), iron()), null));
        assertFalse(plain.func_77569_a(grid(2, 1, iron(), stick()), null));
        // unknown symbol, unused key
        assertThrows(IllegalArgumentException.class, () -> new ShapedOreRecipe(null, out, "sx", 's', stick()));
        assertThrows(IllegalArgumentException.class, () -> new ShapedOreRecipe(null, out, "s", 's', stick(), 'i', iron()));
        // remaining items: Forge's default (empty for plain items)
        NonNullList<?> left = gear.func_179532_b(grid(3, 3, null, stick(), null, stick(), iron(), stick(), null, stick(), null));
        assertEquals(9, left.size());
    }

    @Test
    void shapelessOreRecipe() {
        ItemStack out = new ItemStack(Items.field_151045_i);
        ShapelessOreRecipe r = new ShapelessOreRecipe(null, out, "plankWood", Items.field_151042_j);
        assertTrue(r.func_77569_a(grid(3, 3, null, iron(), null, null, null, planks(4)), null));
        assertTrue(r.func_77569_a(grid(2, 1, planks(0), iron()), null));
        assertFalse(r.func_77569_a(grid(3, 1, planks(0), iron(), stick()), null)); // one too many
        assertFalse(r.func_77569_a(grid(2, 1, planks(0), planks(1)), null));
        // ingredient assignment: the first ingredient takes a stick or iron, the second only a stick; grid order stick, iron
        NonNullList<Ingredient> ings = NonNullList.func_191196_a();
        ings.add(Ingredient.func_193368_a(Items.field_151055_y, Items.field_151042_j));
        ings.add(Ingredient.func_193369_a(stick()));
        ShapelessOreRecipe assign = new ShapelessOreRecipe(null, ings, out);
        assertTrue(assign.func_77569_a(grid(2, 1, stick(), iron()), null));
        assertFalse(assign.func_77569_a(grid(2, 1, iron(), iron()), null));
        assertEquals(2, assign.func_192400_c().size());
        assertTrue(assign.func_194133_a(2, 1));
        // vanilla ShapelessRecipes matches the same way
        IRecipe vanilla = new legacybridge.v1122.net.minecraft.item.crafting.ShapelessRecipes("", out, ings);
        assertTrue(vanilla.func_77569_a(grid(2, 1, stick(), iron()), null));
        assertFalse(vanilla.func_77569_a(grid(2, 1, stick()), null));
    }

    @Test
    void jsonRecipesFromAModFolder() throws Exception {
        Path mod = Files.createTempDirectory("lbjson");
        Path dir = Files.createDirectories(mod.resolve("assets/jsonmod/recipes/sub"));
        Files.writeString(dir.getParent().resolve("_constants.json"), """
                [{"name": "stick", "ingredient": [{"type": "forge:ore_dict", "ore": "stickWood"}]},
                 {"name": "metal", "ingredient": [{"item": "minecraft:iron_ingot"}, {"item": "minecraft:diamond"}]}]""");
        Files.writeString(dir.getParent().resolve("gear.json"), """
                {"type": "forge:ore_shaped", "result": {"item": "minecraft:diamond", "count": 3},
                 "pattern": [" o ", "omo", " o "], "key": {"o": {"item": "#stick"}, "m": {"item": "#metal"}},
                 "conditions": [{"type": "minecraft:item_exists", "item": "minecraft:diamond"}, {"type": "forge:mod_loaded", "modid": "jsonmod"}]}""");
        Files.writeString(dir.resolve("mix.json"), """
                {"type": "minecraft:crafting_shapeless", "result": {"item": "minecraft:stick", "nbt": {"Tag": "x", "N": 2}},
                 "ingredients": [{"item": "minecraft:planks", "data": 1}, {"type": "minecraft:item_nbt", "item": "minecraft:iron_ingot", "nbt": {"A": 1}}]}""");
        Files.writeString(dir.getParent().resolve("skipped.json"), """
                {"type": "forge:ore_shapeless", "result": {"item": "minecraft:diamond"}, "ingredients": [{"item": "minecraft:stick"}],
                 "conditions": [{"type": "forge:not", "value": {"type": "forge:mod_loaded", "modid": "jsonmod"}}]}""");
        try {
            legacybridge.facade.lifecycle.LegacyLifecycle.register("jsonmod", "Json Mod", "1", mod.toString());
            CraftingHelper.loadRecipes(false);
            IRecipe gear = (IRecipe) ForgeRegistries.RECIPES.getValue(new ResourceLocation("jsonmod:gear"));
            assertInstanceOf(ShapedOreRecipe.class, gear);
            assertTrue(gear.func_77569_a(grid(3, 3, null, stick(), null, stick(), new ItemStack(Items.field_151045_i), stick(), null, stick(), null), null));
            assertTrue(gear.func_77569_a(grid(3, 3, null, stick(), null, stick(), iron(), stick(), null, stick(), null), null));
            assertEquals(3, gear.func_77572_b(grid(3, 3)).func_190916_E());
            IRecipe mix = (IRecipe) ForgeRegistries.RECIPES.getValue(new ResourceLocation("jsonmod:sub/mix"));
            assertInstanceOf(legacybridge.v1122.net.minecraft.item.crafting.ShapelessRecipes.class, mix);
            assertEquals("x", mix.func_77571_b().func_77978_p().func_74779_i("Tag"));
            ItemStack tagged = iron();
            var tag = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
            tag.func_74768_a("A", 1);
            tagged.func_77982_d(tag);
            assertTrue(mix.func_77569_a(grid(2, 1, tagged, planks(1)), null));
            assertFalse(mix.func_77569_a(grid(2, 1, iron(), planks(1)), null));   // item_nbt: the tag must match
            assertFalse(ForgeRegistries.RECIPES.containsKey(new ResourceLocation("jsonmod:skipped")));
        } finally {
            Loader.instance().resetForTests();
        }
    }
}
