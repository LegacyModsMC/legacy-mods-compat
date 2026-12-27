package legacybridge.v1122.mezz.jei.api.gui;

/** What a recipe's item slots and fluid slots have in common. */
public interface IGuiIngredientGroup<T> {
    void set(int slotIndex, java.util.List<T> ingredients);
    void set(int slotIndex, T ingredient);
    void set(legacybridge.v1122.mezz.jei.api.ingredients.IIngredients ingredients);
    void addTooltipCallback(ITooltipCallback<T> tooltipCallback);
    java.util.Map<Integer, ? extends IGuiIngredient<T>> getGuiIngredients();
    // shortcut: accepted and unused (it only makes a mod's wrapped crafting recipe follow the looked-up colour); wire it up with those wrappers
    default void setOverrideDisplayFocus(legacybridge.v1122.mezz.jei.api.recipe.IFocus<T> focus) {}
}
