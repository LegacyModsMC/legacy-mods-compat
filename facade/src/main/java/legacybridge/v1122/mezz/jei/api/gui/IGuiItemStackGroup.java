package legacybridge.v1122.mezz.jei.api.gui;

import legacybridge.v1122.net.minecraft.item.ItemStack;

/** A recipe's item slots: {@code init} places one (x, y: the 18x18 slot's top-left), {@code set} fills it. */
public interface IGuiItemStackGroup extends IGuiIngredientGroup<ItemStack> {
    void init(int slotIndex, boolean input, int xPosition, int yPosition);
    void set(int slotIndex, java.util.List<ItemStack> ingredients);
    void set(int slotIndex, ItemStack ingredient);
    /** Fills the slots in order from a recipe's ingredients (inputs, then outputs). */
    default void set(legacybridge.v1122.mezz.jei.api.ingredients.IIngredients ingredients) {
        int i = 0;
        for (var l : ingredients.<ItemStack>getInputs(ItemStack.class)) set(i++, l);
        for (var l : ingredients.<ItemStack>getOutputs(ItemStack.class)) set(i++, l);
    }
    java.util.Map<Integer, ? extends IGuiIngredient<ItemStack>> getGuiIngredients();
}
