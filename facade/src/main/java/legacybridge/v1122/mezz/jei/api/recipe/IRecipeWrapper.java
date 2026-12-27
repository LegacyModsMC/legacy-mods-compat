package legacybridge.v1122.mezz.jei.api.recipe;

public interface IRecipeWrapper {
    void getIngredients(legacybridge.v1122.mezz.jei.api.ingredients.IIngredients ingredients);
    /** Drawn after the category's extras; recipeWidth/Height are the background's size. */
    default void drawInfo(legacybridge.v1122.net.minecraft.client.Minecraft minecraft, int recipeWidth, int recipeHeight, int mouseX, int mouseY) {}
    default java.util.List<String> getTooltipStrings(int mouseX, int mouseY) { return java.util.Collections.emptyList(); }
    default boolean handleClick(legacybridge.v1122.net.minecraft.client.Minecraft minecraft, int mouseX, int mouseY, int mouseButton) { return false; }
}
