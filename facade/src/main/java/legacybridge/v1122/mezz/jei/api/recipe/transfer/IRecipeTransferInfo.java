package legacybridge.v1122.mezz.jei.api.recipe.transfer;

import legacybridge.v1122.net.minecraft.inventory.Container;
import legacybridge.v1122.net.minecraft.inventory.Slot;

public interface IRecipeTransferInfo<C extends Container> {
    Class<C> getContainerClass();
    String getRecipeCategoryUid();
    boolean canHandle(C container);
    java.util.List<Slot> getRecipeSlots(C container);
    java.util.List<Slot> getInventorySlots(C container);
    /** JEI 4.4+: a max transfer moves only whole sets */
    default boolean requireCompleteSets() { return true; }
}
