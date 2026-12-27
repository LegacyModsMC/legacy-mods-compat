package legacybridge.v1122.mezz.jei.api;

public interface IJeiRuntime {
    IRecipesGui getRecipesGui();
    default IRecipeRegistry getRecipeRegistry() { return new IRecipeRegistry() {}; }
    default IIngredientFilter getIngredientFilter() { return new IIngredientFilter() {}; }
}
