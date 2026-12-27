package legacybridge.backend;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Display-only vanilla crafting recipes for the legacy recipes (D19), for recipe viewers such as JEI: the
 * legacy recipe's own ingredients (1.12.2 getIngredients, and width/height when shaped) and output. They
 * are never registered as recipes; crafting still goes through LegacyCraftingRecipe.
 */
public final class LegacyJeiRecipes {
    private LegacyJeiRecipes() {}

    public static List<RecipeHolder<CraftingRecipe>> crafting() {
        List<RecipeHolder<CraftingRecipe>> out = new ArrayList<>();
        var reg = legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES;
        for (Object key : reg.getKeys()) {
            try {
                var r = (legacybridge.v1122.net.minecraft.item.crafting.IRecipe) reg.getValue((legacybridge.v1122.net.minecraft.util.ResourceLocation) key);
                var display = display(r);
                if (display != null) out.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE,
                        Identifier.fromNamespaceAndPath("legacybridge", "display/" + key.toString().toLowerCase(java.util.Locale.ROOT).replace(':', '/').replaceAll("[^a-z0-9/._-]", "_"))), display));
            } catch (RuntimeException e) {
                LegacyBridgeMod.LOG.debug("no display for legacy recipe {}", key, e);
            }
        }
        return out;
    }

    private static CraftingRecipe display(legacybridge.v1122.net.minecraft.item.crafting.IRecipe r) {
        ItemStack result = LegacyStacks.toModern(r.func_77571_b());
        if (result.isEmpty()) return null; // special recipes (dyeing, attachments) have no fixed output
        List<Optional<Ingredient>> slots = new ArrayList<>();
        for (Object o : r.func_192400_c()) slots.add(ingredient((legacybridge.v1122.net.minecraft.item.crafting.Ingredient) o));
        if (slots.isEmpty() || slots.stream().allMatch(Optional::isEmpty)) return null;
        var info = new Recipe.CommonInfo(false);
        var book = new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, "");
        if (r instanceof legacybridge.v1122.net.minecraftforge.common.crafting.IShapedRecipe shaped
                && shaped.getRecipeWidth() * shaped.getRecipeHeight() == slots.size())
            return new ShapedRecipe(info, book, new ShapedRecipePattern(shaped.getRecipeWidth(), shaped.getRecipeHeight(), slots, Optional.empty()),
                    ItemStackTemplate.fromNonEmptyStack(result));
        return new ShapelessRecipe(info, book, ItemStackTemplate.fromNonEmptyStack(result), slots.stream().flatMap(Optional::stream).toList());
    }

    /** Any of the legacy ingredient's stacks; empty for an empty slot. */
    private static Optional<Ingredient> ingredient(legacybridge.v1122.net.minecraft.item.crafting.Ingredient l) {
        List<Ingredient> options = new ArrayList<>();
        List<legacybridge.v1122.net.minecraft.item.ItemStack> stacks = new ArrayList<>();
        for (var s : l.func_193365_a()) { // a wildcard vanilla item with subtypes (any planks) shows every one of them
            boolean any = s.func_77952_i() == legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE;
            if (any && s.func_77973_b().func_77614_k() && LegacyRegistration.modernItem(s.func_77973_b()) == null)
                for (int meta = 0; meta < 16; meta++) stacks.add(new legacybridge.v1122.net.minecraft.item.ItemStack(s.func_77973_b(), 1, meta));
            else stacks.add(s);
        }
        for (var s : stacks) {
            var copy = s.func_77946_l();
            boolean any = copy.func_77952_i() == legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE;
            if (any) copy.func_77964_b(0);
            ItemStack m = LegacyStacks.toModern(copy);
            if (m.isEmpty()) continue;
            m.setCount(1);
            boolean bridged = m.getItem() instanceof LegacyBridgeItem || m.getItem() instanceof LegacyBridgeBlockItem;
            boolean variant = !any && bridged;
            // a bridged item's one variant exactly: its components, or (variant 0, no NBT) none at all, so "rubber" isn't any ic2:crafting
            Ingredient opt = variant ? net.neoforged.neoforge.common.crafting.DataComponentIngredient.of(m.getComponentsPatch().isEmpty(), m) : Ingredient.of(m.getItem());
            if (variant || options.stream().noneMatch(o -> o.test(m))) options.add(opt); // no duplicates (several metas -> one item)
        }
        if (options.isEmpty()) return Optional.empty();
        return Optional.of(options.size() == 1 ? options.get(0) : net.neoforged.neoforge.common.crafting.CompoundIngredient.of(options.toArray(new Ingredient[0])));
    }
}
