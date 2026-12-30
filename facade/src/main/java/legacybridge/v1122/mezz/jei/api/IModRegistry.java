package legacybridge.v1122.mezz.jei.api;

public interface IModRegistry {
    IJeiHelpers getJeiHelpers();
    void addRecipeCategories(legacybridge.v1122.mezz.jei.api.recipe.IRecipeCategory... recipeCategories);
    void addRecipeHandlers(legacybridge.v1122.mezz.jei.api.recipe.IRecipeHandler... recipeHandlers);
    /** Older JEI 4: each recipe goes to the category its handler names. */
    void addRecipes(java.util.Collection recipes);
    /** Newer JEI 4: recipes for one category, wrapped by the factory registered with {@link #handleRecipes}. */
    void addRecipes(java.util.Collection<?> recipes, String recipeCategoryUid);
    <T> void handleRecipes(Class<T> recipeClass, legacybridge.v1122.mezz.jei.api.recipe.IRecipeWrapperFactory<T> factory, String recipeCategoryUid);
    void addRecipeCategoryCraftingItem(legacybridge.v1122.net.minecraft.item.ItemStack craftingItem, String... recipeCategoryUids);
    void addRecipeCatalyst(Object catalystIngredient, String... recipeCategoryUids);
    legacybridge.v1122.mezz.jei.api.recipe.transfer.IRecipeTransferRegistry getRecipeTransferRegistry();
    void addAdvancedGuiHandlers(legacybridge.v1122.mezz.jei.api.gui.IAdvancedGuiHandler<?>... advancedGuiHandlers);
    default void addRecipeClickArea(Class<? extends legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer> guiClass, int xPos, int yPos, int width, int height, String... recipeCategoryUids) {}
    default void addIngredientInfo(Object ingredient, legacybridge.v1122.mezz.jei.api.recipe.IIngredientType type, String... description) {}
    /** JEI 4.15: ingredients dragged into a window. shortcut: remembered by nobody, so the drag does nothing yet. */
    default <T extends legacybridge.v1122.net.minecraft.client.gui.GuiScreen> void addGhostIngredientHandler(Class<T> guiClass, legacybridge.v1122.mezz.jei.api.gui.IGhostIngredientHandler<T> handler) {}
    /** The old name of addIngredientInfo. shortcut: info pages aren't shown, as there; when a mod's help text is missed */
    default void addDescription(legacybridge.v1122.net.minecraft.item.ItemStack itemStack, String... descriptionKeys) {}
    default legacybridge.v1122.mezz.jei.api.ingredients.IIngredientRegistry getIngredientRegistry() {
        return new legacybridge.v1122.mezz.jei.api.ingredients.IIngredientRegistry() {
            @Override public <V> void addIngredientsAtRuntime(Class<V> ingredientClass, java.util.List<V> ingredients) {}
        };
    }
}
