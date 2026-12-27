package legacybridge.v1122.mezz.jei.api.recipe.wrapper;

/** A crafting recipe that lays itself out. */
public interface ICustomCraftingRecipeWrapper extends ICraftingRecipeWrapper {
    void setRecipe(legacybridge.v1122.mezz.jei.api.gui.IRecipeLayout recipeLayout, legacybridge.v1122.mezz.jei.api.ingredients.IIngredients ingredients);
}
