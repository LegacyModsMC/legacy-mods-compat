package legacybridge.v1122.mezz.jei.api.recipe;

import legacybridge.v1122.net.minecraft.item.ItemStack;

import java.util.List;

public interface IStackHelper {
    /** The variants a stack stands for: all of them for the "any" metadata, else itself. */
    List<ItemStack> getSubtypes(ItemStack itemStack);
    /** One list of alternatives per recipe input (a stack, an ingredient, an ore dictionary name, or a collection of those). */
    List<List<ItemStack>> expandRecipeItemStackInputs(List inputs);
}
