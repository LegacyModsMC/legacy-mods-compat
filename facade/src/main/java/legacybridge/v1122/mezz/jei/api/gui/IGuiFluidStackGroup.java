package legacybridge.v1122.mezz.jei.api.gui;

import legacybridge.v1122.net.minecraftforge.fluids.FluidStack;

public interface IGuiFluidStackGroup extends IGuiIngredientGroup<FluidStack> {
    void init(int slotIndex, boolean input, int xPosition, int yPosition, int width, int height, int capacityMb, boolean showCapacity, IDrawable overlay);
    void set(int slotIndex, java.util.List<FluidStack> ingredients);
    void set(int slotIndex, FluidStack ingredient);
    /** Fills the slots in order from a recipe's ingredients (inputs, then outputs), as for item slots. */
    default void set(legacybridge.v1122.mezz.jei.api.ingredients.IIngredients ingredients) {
        int i = 0;
        for (var l : ingredients.<FluidStack>getInputs(FluidStack.class)) set(i++, l);
        for (var l : ingredients.<FluidStack>getOutputs(FluidStack.class)) set(i++, l);
    }
    java.util.Map<Integer, ? extends IGuiIngredient<FluidStack>> getGuiIngredients();
}
