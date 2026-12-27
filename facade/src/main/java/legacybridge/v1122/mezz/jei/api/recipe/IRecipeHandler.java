package legacybridge.v1122.mezz.jei.api.recipe;

/** Older JEI 4: turns one kind of recipe object into a wrapper and names its category. */
public interface IRecipeHandler<T> {
    Class<T> getRecipeClass();
    String getRecipeCategoryUid(T recipe);
    IRecipeWrapper getRecipeWrapper(T recipe);
    boolean isRecipeValid(T recipe);
}
