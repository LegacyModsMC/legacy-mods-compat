package legacybridge.v1122.mezz.jei.api.recipe;

@FunctionalInterface
public interface IRecipeWrapperFactory<T> {
    IRecipeWrapper getRecipeWrapper(T recipe);
}
