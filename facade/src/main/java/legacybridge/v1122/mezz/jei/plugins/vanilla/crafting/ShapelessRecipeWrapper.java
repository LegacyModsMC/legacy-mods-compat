package legacybridge.v1122.mezz.jei.plugins.vanilla.crafting;

import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.item.crafting.IRecipe;

/** JEI 4.x's wrapper of a crafting recipe (an internal class: IC2 Classic extends it). */
public class ShapelessRecipeWrapper<T extends IRecipe> implements legacybridge.v1122.mezz.jei.api.recipe.wrapper.ICraftingRecipeWrapper {
    private final legacybridge.v1122.mezz.jei.api.IJeiHelpers jeiHelpers;
    protected final T recipe;

    public ShapelessRecipeWrapper(legacybridge.v1122.mezz.jei.api.IJeiHelpers jeiHelpers, T recipe) {
        this.jeiHelpers = jeiHelpers;
        this.recipe = recipe;
    }

    @Override public void getIngredients(legacybridge.v1122.mezz.jei.api.ingredients.IIngredients ingredients) {
        ingredients.setInputLists(ItemStack.class, jeiHelpers.getStackHelper().expandRecipeItemStackInputs(recipe.func_192400_c()));
        ingredients.setOutput(ItemStack.class, recipe.func_77571_b());
    }
}
