package legacybridge.v1122.mezz.jei.api;

/** JEI 4's recipe registry. shortcut: adding and removing at run time is accepted and ignored. */
public interface IRecipeRegistry {
    default void addRecipe(legacybridge.v1122.mezz.jei.api.recipe.IRecipeWrapper recipe, String recipeCategoryUid) {}
    default void removeRecipe(legacybridge.v1122.mezz.jei.api.recipe.IRecipeWrapper recipe, String recipeCategoryUid) {}
    default <V> legacybridge.v1122.mezz.jei.api.recipe.IFocus<V> createFocus(legacybridge.v1122.mezz.jei.api.recipe.IFocus.Mode mode, V ingredient) {
        return new legacybridge.v1122.mezz.jei.api.recipe.IFocus<>() {
            @Override public V getValue() { return ingredient; }
            @Override public Mode getMode() { return mode; }
        };
    }
}
