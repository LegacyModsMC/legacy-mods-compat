package legacybridge.v1122.mezz.jei.api.ingredients;

public interface IIngredientRegistry {
    <V> void addIngredientsAtRuntime(Class<V> ingredientClass, java.util.List<V> ingredients);
}
