// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2's SidedInvWrapper: one face of an
// ISidedInventory as an IItemHandler (IC2's machines hand this out for a face; slot i is getSlotsForFace(side)[i]).
package legacybridge.v1122.net.minecraftforge.items.wrapper;

import legacybridge.v1122.net.minecraft.inventory.ISidedInventory;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraftforge.items.ItemHandlerHelper;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SidedInvWrapper implements legacybridge.v1122.net.minecraftforge.items.IItemHandlerModifiable {
    protected final ISidedInventory inv;
    protected final EnumFacing side;

    public SidedInvWrapper(ISidedInventory inv, EnumFacing side) { this.inv = inv; this.side = side; }
    protected SidedInvWrapper() { this.inv = null; this.side = null; }

    public static int getSlot(ISidedInventory inv, int slot, EnumFacing side) {
        int[] slots = inv.func_180463_a(side);
        return slot < slots.length ? slots[slot] : -1;
    }

    @Override public boolean equals(Object o) { return o instanceof SidedInvWrapper w && w.inv == inv && w.side == side; }
    @Override public int hashCode() { return 31 * System.identityHashCode(inv) + (side == null ? 0 : side.hashCode()); }

    @Override public int getSlots() { return inv.func_180463_a(side).length; }
    @Override public ItemStack getStackInSlot(int slot) {
        int i = getSlot(inv, slot, side);
        return i == -1 ? ItemStack.field_190927_a : inv.func_70301_a(i);
    }
    @Override public int getSlotLimit(int slot) { return inv.func_70297_j_(); }
    public boolean isItemValid(int slot, ItemStack stack) {
        int i = getSlot(inv, slot, side);
        return i != -1 && inv.func_94041_b(i, stack);
    }

    @Override public void setStackInSlot(int slot, ItemStack stack) {
        int i = getSlot(inv, slot, side);
        if (i != -1) inv.func_70299_a(i, stack);
    }

    private void set(int i, ItemStack stack) { inv.func_70296_d(); inv.func_70299_a(i, stack); }

    @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.func_190926_b()) return ItemStack.field_190927_a;
        int i = getSlot(inv, slot, side);
        if (i == -1) return stack;
        ItemStack inSlot = inv.func_70301_a(i);
        int room;
        if (!inSlot.func_190926_b()) {
            if (inSlot.func_190916_E() >= Math.min(inSlot.func_77976_d(), getSlotLimit(slot))) return stack;
            if (!ItemHandlerHelper.canItemStacksStack(stack, inSlot)) return stack;
            if (!inv.func_180462_a(i, stack, side) || !inv.func_94041_b(i, stack)) return stack;
            room = Math.min(stack.func_77976_d(), getSlotLimit(slot)) - inSlot.func_190916_E();
            if (stack.func_190916_E() <= room) {
                if (!simulate) { ItemStack copy = stack.func_77946_l(); copy.func_190917_f(inSlot.func_190916_E()); set(i, copy); }
                return ItemStack.field_190927_a;
            }
            stack = stack.func_77946_l();
            if (simulate) { stack.func_190918_g(room); return stack; }
            ItemStack copy = stack.func_77979_a(room);
            copy.func_190917_f(inSlot.func_190916_E());
            set(i, copy);
            return stack;
        }
        if (!inv.func_180462_a(i, stack, side) || !inv.func_94041_b(i, stack)) return stack;
        room = Math.min(stack.func_77976_d(), getSlotLimit(slot));
        if (room < stack.func_190916_E()) {
            stack = stack.func_77946_l();
            if (simulate) { stack.func_190918_g(room); return stack; }
            set(i, stack.func_77979_a(room));
            return stack;
        }
        if (!simulate) set(i, stack);
        return ItemStack.field_190927_a;
    }

    @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount == 0) return ItemStack.field_190927_a;
        int i = getSlot(inv, slot, side);
        if (i == -1) return ItemStack.field_190927_a;
        ItemStack inSlot = inv.func_70301_a(i);
        if (inSlot.func_190926_b() || !inv.func_180461_b(i, inSlot, side)) return ItemStack.field_190927_a;
        if (simulate) {
            if (inSlot.func_190916_E() < amount) return inSlot.func_77946_l();
            ItemStack copy = inSlot.func_77946_l();
            copy.func_190920_e(amount);
            return copy;
        }
        ItemStack out = inv.func_70298_a(i, Math.min(inSlot.func_190916_E(), amount));
        inv.func_70296_d();
        return out;
    }
}
