package legacybridge.v1122.mezz.jei.api.recipe;

import legacybridge.v1122.mezz.jei.api.gui.IDrawable;
import legacybridge.v1122.mezz.jei.api.gui.IRecipeLayout;
import legacybridge.v1122.mezz.jei.api.ingredients.IIngredients;

public interface IRecipeCategory<T extends IRecipeWrapper> {
    String getUid();
    String getTitle();
    default String getModName() { return ""; }
    IDrawable getBackground();
    default IDrawable getIcon() { return null; }
    /** Drawn over the background, before the slots. */
    default void drawExtras(legacybridge.v1122.net.minecraft.client.Minecraft minecraft) {}
    void setRecipe(IRecipeLayout recipeLayout, T recipeWrapper, IIngredients ingredients);
    default java.util.List<String> getTooltipStrings(int mouseX, int mouseY) { return java.util.Collections.emptyList(); }
}
