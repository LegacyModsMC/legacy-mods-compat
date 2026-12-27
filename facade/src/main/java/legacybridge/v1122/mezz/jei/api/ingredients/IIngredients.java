package legacybridge.v1122.mezz.jei.api.ingredients;

import java.util.List;

/** A recipe's inputs and outputs by ingredient class (ItemStack, FluidStack); each slot a list of alternatives. */
public interface IIngredients {
    default <T> void setInput(legacybridge.v1122.mezz.jei.api.recipe.IIngredientType<T> type, T input) { setInput(type.getIngredientClass(), input); }
    default <T> void setOutput(legacybridge.v1122.mezz.jei.api.recipe.IIngredientType<T> type, T output) { setOutput(type.getIngredientClass(), output); }
    <T> void setInput(Class<? extends T> ingredientClass, T input);
    <T> void setInputs(Class<? extends T> ingredientClass, List<T> input);
    <T> void setInputLists(Class<? extends T> ingredientClass, List<List<T>> inputs);
    <T> void setOutput(Class<? extends T> ingredientClass, T output);
    <T> void setOutputs(Class<? extends T> ingredientClass, List<T> outputs);
    <T> void setOutputLists(Class<? extends T> ingredientClass, List<List<T>> outputs);
    <T> List<List<T>> getInputs(Class<? extends T> ingredientClass);
    <T> List<List<T>> getOutputs(Class<? extends T> ingredientClass);
}
