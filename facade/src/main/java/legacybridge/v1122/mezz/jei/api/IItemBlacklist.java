package legacybridge.v1122.mezz.jei.api;

import legacybridge.v1122.net.minecraft.item.ItemStack;

/** Old JEI 4 item blacklist; LegacyJei records it with IIngredientBlacklist's. */
public interface IItemBlacklist {
    default void addItemToBlacklist(ItemStack stack) {}
    default void removeItemFromBlacklist(ItemStack stack) {}
    default boolean isItemBlacklisted(ItemStack stack) { return false; }
}
