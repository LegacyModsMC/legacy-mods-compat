package legacybridge.v1122.mezz.jei.api.recipe.transfer;

public interface IRecipeTransferRegistry {
    /** JEI 4's basic handler over a mod's own slot lists. */
    <C extends legacybridge.v1122.net.minecraft.inventory.Container> void addRecipeTransferHandler(IRecipeTransferInfo<C> info);
    void addRecipeTransferHandler(IRecipeTransferHandler<?> recipeTransferHandler, String recipeCategoryUid);
    /** JEI 4's basic handler: the recipe goes into a container's slot range from its inventory slot range. */
    void addRecipeTransferHandler(Class<? extends legacybridge.v1122.net.minecraft.inventory.Container> containerClass, String recipeCategoryUid, int recipeSlotStart, int recipeSlotCount, int inventorySlotStart, int inventorySlotCount);
    /** shortcut: ignored; a universal "+" handler is for one container across all categories, add when a mod's "+" is wanted there */
    default void addUniversalRecipeTransferHandler(legacybridge.v1122.mezz.jei.api.recipe.transfer.IRecipeTransferHandler handler) {}
}
