package legacybridge.v1122.mezz.jei.api.gui;

public interface IRecipeLayout {
    IGuiItemStackGroup getItemStacks();
    IGuiFluidStackGroup getFluidStacks();
    @SuppressWarnings("unchecked")
    default <T> IGuiIngredientGroup<T> getIngredientsGroup(Class<T> ingredientClass) {
        return (IGuiIngredientGroup<T>) (ingredientClass == legacybridge.v1122.net.minecraftforge.fluids.FluidStack.class ? getFluidStacks() : getItemStacks());
    }
    /** Null: opened without looking anything up. */
    default legacybridge.v1122.mezz.jei.api.recipe.IFocus<?> getFocus() { return null; }
    default legacybridge.v1122.mezz.jei.api.recipe.IRecipeCategory getRecipeCategory() { return null; }
}
