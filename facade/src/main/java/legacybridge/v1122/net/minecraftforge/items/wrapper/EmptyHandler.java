package legacybridge.v1122.net.minecraftforge.items.wrapper;

import legacybridge.v1122.net.minecraft.item.ItemStack;

/** Forge 1.12.2's EmptyHandler: no slots. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EmptyHandler implements legacybridge.v1122.net.minecraftforge.items.IItemHandlerModifiable {
    public EmptyHandler() {}
    public int getSlots() { return 0; }
    public ItemStack getStackInSlot(int slot) { return ItemStack.field_190927_a; }
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
    public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.field_190927_a; }
    public void setStackInSlot(int slot, ItemStack stack) {}
    public int getSlotLimit(int slot) { return 0; }
    public boolean isItemValid(int slot, ItemStack stack) { return false; }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraftforge.items.IItemHandler INSTANCE = new EmptyHandler();
}
