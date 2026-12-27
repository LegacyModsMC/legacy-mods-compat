package legacybridge.v1122.mezz.jei.api;

/** JEI 4.x plugin; every step is optional (older plugins implement all of them, newer ones only what they use). */
public interface IModPlugin {
    default void registerItemSubtypes(ISubtypeRegistry subtypeRegistry) {}
    default void registerIngredients(legacybridge.v1122.mezz.jei.api.ingredients.IModIngredientRegistration registry) {}
    default void registerCategories(legacybridge.v1122.mezz.jei.api.recipe.IRecipeCategoryRegistration registry) {}
    default void register(IModRegistry registry) {}
    default void onRuntimeAvailable(IJeiRuntime jeiRuntime) {}
}
