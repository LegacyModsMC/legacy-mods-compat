// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.items;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IItemHandler {
    default int getSlots() {
        legacybridge.facade.Stub.hit("IItemHandler.getSlots()I");
        return 0;
    }
    default legacybridge.v1122.net.minecraft.item.ItemStack getStackInSlot(int p0) {
        legacybridge.facade.Stub.hit("IItemHandler.getStackInSlot(I)Lnet/minecraft/item/ItemStack;");
        return null;
    }
    default legacybridge.v1122.net.minecraft.item.ItemStack insertItem(int p0, legacybridge.v1122.net.minecraft.item.ItemStack p1, boolean p2) {
        legacybridge.facade.Stub.hit("IItemHandler.insertItem(ILnet/minecraft/item/ItemStack;Z)Lnet/minecraft/item/ItemStack;");
        return null;
    }
    default legacybridge.v1122.net.minecraft.item.ItemStack extractItem(int p0, int p1, boolean p2) {
        legacybridge.facade.Stub.hit("IItemHandler.extractItem(IIZ)Lnet/minecraft/item/ItemStack;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    default int getSlotLimit(int p0) {
        legacybridge.facade.Stub.hit("IItemHandler.getSlotLimit(I)I");
        return 0;
    }
    // ---- added by tools/stubgen --merge
    default boolean isItemValid(int slot, legacybridge.v1122.net.minecraft.item.ItemStack stack) { return true; }
}
