package legacybridge.v1122.mezz.jei.api;

public interface IJeiHelpers {
    IGuiHelper getGuiHelper();
    default legacybridge.v1122.mezz.jei.api.ingredients.IIngredientBlacklist getIngredientBlacklist() { return new legacybridge.v1122.mezz.jei.api.ingredients.IIngredientBlacklist() {}; }
    default IItemBlacklist getItemBlacklist() { return new IItemBlacklist() {}; }
    legacybridge.v1122.mezz.jei.api.recipe.IStackHelper getStackHelper();
    legacybridge.v1122.mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper recipeTransferHandlerHelper();
}
