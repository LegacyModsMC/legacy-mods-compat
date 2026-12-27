package legacybridge.v1122.mezz.jei.api.gui;

public interface IGuiIngredient<T> {
    T getDisplayedIngredient();
    java.util.List<T> getAllIngredients();
    boolean isInput();
}
