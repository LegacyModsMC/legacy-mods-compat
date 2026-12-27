package legacybridge.v1122.mezz.jei.api.recipe;

/** JEI 4.8+: categories are registered in their own step, before recipes (BuildCraft's plugin uses it). */
public interface IRecipeCategoryRegistration {
    void addRecipeCategories(IRecipeCategory... recipeCategories);
    legacybridge.v1122.mezz.jei.api.IJeiHelpers getJeiHelpers();
}
