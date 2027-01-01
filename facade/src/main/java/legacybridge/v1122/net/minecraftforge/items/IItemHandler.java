package legacybridge.v1122.net.minecraftforge.items;

import legacybridge.facade.Stub;
import legacybridge.v1122.net.minecraft.item.ItemStack;

public interface IItemHandler {
    default int getSlots() {
        Stub.hit("IItemHandler.getSlots()I");
        return 0;
    }
    default ItemStack getStackInSlot(int p0) {
        Stub.hit("IItemHandler.getStackInSlot(I)Lnet/minecraft/item/ItemStack;");
        return null;
    }
    default ItemStack insertItem(int p0, ItemStack p1, boolean p2) {
        Stub.hit("IItemHandler.insertItem(ILnet/minecraft/item/ItemStack;Z)Lnet/minecraft/item/ItemStack;");
        return null;
    }
    default ItemStack extractItem(int p0, int p1, boolean p2) {
        Stub.hit("IItemHandler.extractItem(IIZ)Lnet/minecraft/item/ItemStack;");
        return null;
    }
    default int getSlotLimit(int p0) {
        Stub.hit("IItemHandler.getSlotLimit(I)I");
        return 0;
    }
    default boolean isItemValid(int slot, ItemStack stack) { return true; }
}
