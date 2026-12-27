package legacybridge.v1122.mezz.jei.api.recipe;

/** JEI 4.12+: the kind of an ingredient (item, fluid). */
public interface IIngredientType<T> {
    Class<? extends T> getIngredientClass();
}
