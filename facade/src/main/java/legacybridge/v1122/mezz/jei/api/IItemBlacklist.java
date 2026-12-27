package legacybridge.v1122.mezz.jei.api;

/** Old JEI 4 item blacklist; LegacyJei records it with IIngredientBlacklist's. */
public interface IItemBlacklist {
    default void addItemToBlacklist(legacybridge.v1122.net.minecraft.item.ItemStack stack) {}
    default void removeItemFromBlacklist(legacybridge.v1122.net.minecraft.item.ItemStack stack) {}
    default boolean isItemBlacklisted(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return false; }
}
