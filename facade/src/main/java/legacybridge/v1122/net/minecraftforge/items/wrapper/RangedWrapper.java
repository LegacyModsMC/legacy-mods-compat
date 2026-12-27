package legacybridge.v1122.net.minecraftforge.items.wrapper;

import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraftforge.items.IItemHandlerModifiable;

/** Forge 1.12.2's RangedWrapper: slots [minSlot, maxSlot) of another handler. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RangedWrapper implements IItemHandlerModifiable {
    private final IItemHandlerModifiable compose;
    private final int minSlot, maxSlot;

    public RangedWrapper(IItemHandlerModifiable compose, int minSlot, int maxSlotExclusive) {
        if (maxSlotExclusive <= minSlot) throw new IllegalArgumentException("Max slot must be greater than min slot");
        this.compose = compose; this.minSlot = minSlot; this.maxSlot = maxSlotExclusive;
    }
    protected RangedWrapper() { this(null, 0, 1); }

    public int getSlots() { return maxSlot - minSlot; }
    private boolean in(int slot) { return slot >= 0 && slot + minSlot < maxSlot; }
    public ItemStack getStackInSlot(int slot) { return in(slot) ? compose.getStackInSlot(slot + minSlot) : ItemStack.field_190927_a; }
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return in(slot) ? compose.insertItem(slot + minSlot, stack, simulate) : stack; }
    public ItemStack extractItem(int slot, int amount, boolean simulate) { return in(slot) ? compose.extractItem(slot + minSlot, amount, simulate) : ItemStack.field_190927_a; }
    public void setStackInSlot(int slot, ItemStack stack) { if (in(slot)) compose.setStackInSlot(slot + minSlot, stack); }
    public int getSlotLimit(int slot) { return in(slot) ? compose.getSlotLimit(slot + minSlot) : 0; }
    public boolean isItemValid(int slot, ItemStack stack) { return in(slot) && compose.isItemValid(slot + minSlot, stack); }
}
