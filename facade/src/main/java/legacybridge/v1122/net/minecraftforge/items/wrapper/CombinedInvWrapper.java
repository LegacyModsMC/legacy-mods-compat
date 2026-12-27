package legacybridge.v1122.net.minecraftforge.items.wrapper;

import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraftforge.items.IItemHandlerModifiable;

/** Forge 1.12.2's CombinedInvWrapper: several handlers as one list of slots, in order. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class CombinedInvWrapper implements IItemHandlerModifiable {
    public IItemHandlerModifiable[] itemHandler;
    protected int[] baseIndex;
    protected int slotCount;

    public CombinedInvWrapper(IItemHandlerModifiable... itemHandler) {
        this.itemHandler = itemHandler;
        this.baseIndex = new int[itemHandler.length];
        int index = 0;
        for (int i = 0; i < itemHandler.length; i++) { index += itemHandler[i].getSlots(); baseIndex[i] = index; }
        this.slotCount = index;
    }
    protected CombinedInvWrapper() {}

    protected int getIndexForSlot(int slot) {
        if (slot < 0) return -1;
        for (int i = 0; i < baseIndex.length; i++) if (slot - baseIndex[i] < 0) return i;
        return -1;
    }
    protected IItemHandlerModifiable getHandlerFromIndex(int index) {
        if (index < 0 || index >= itemHandler.length) return new EmptyHandler();
        return itemHandler[index];
    }
    protected int getSlotFromIndex(int slot, int index) {
        if (index <= 0 || index >= baseIndex.length) return slot;
        return slot - baseIndex[index - 1];
    }

    public void setStackInSlot(int slot, ItemStack stack) { int i = getIndexForSlot(slot); getHandlerFromIndex(i).setStackInSlot(getSlotFromIndex(slot, i), stack); }
    public int getSlots() { return slotCount; }
    public ItemStack getStackInSlot(int slot) { int i = getIndexForSlot(slot); return getHandlerFromIndex(i).getStackInSlot(getSlotFromIndex(slot, i)); }
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { int i = getIndexForSlot(slot); return getHandlerFromIndex(i).insertItem(getSlotFromIndex(slot, i), stack, simulate); }
    public ItemStack extractItem(int slot, int amount, boolean simulate) { int i = getIndexForSlot(slot); return getHandlerFromIndex(i).extractItem(getSlotFromIndex(slot, i), amount, simulate); }
    public int getSlotLimit(int slot) { int i = getIndexForSlot(slot); return getHandlerFromIndex(i).getSlotLimit(getSlotFromIndex(slot, i)); }
    public boolean isItemValid(int slot, ItemStack stack) { int i = getIndexForSlot(slot); return getHandlerFromIndex(i).isItemValid(getSlotFromIndex(slot, i), stack); }
}
