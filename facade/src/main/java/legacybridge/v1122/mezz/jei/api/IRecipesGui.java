package legacybridge.v1122.mezz.jei.api;

public interface IRecipesGui {
    void showCategories(java.util.List<String> recipeCategoryUids);
    <V> void show(legacybridge.v1122.mezz.jei.api.recipe.IFocus<V> focus);
}
