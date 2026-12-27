// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2's InvWrapper: an IInventory as an
// IItemHandler (IC2's machines hand this out as their item capability).
package legacybridge.v1122.net.minecraftforge.items.wrapper;

import legacybridge.v1122.net.minecraft.inventory.IInventory;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraftforge.items.ItemHandlerHelper;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class InvWrapper implements legacybridge.v1122.net.minecraftforge.items.IItemHandlerModifiable {
    private final IInventory inv;

    public InvWrapper(IInventory inv) { this.inv = inv; }
    protected InvWrapper() { this.inv = null; }

    public IInventory getInv() { return inv; }

    @Override public boolean equals(Object o) { return o instanceof InvWrapper w && w.inv == inv; }
    @Override public int hashCode() { return System.identityHashCode(inv); }

    @Override public int getSlots() { return inv.func_70302_i_(); }
    @Override public ItemStack getStackInSlot(int slot) { return inv.func_70301_a(slot); }
    @Override public int getSlotLimit(int slot) { return inv.func_70297_j_(); }
    public boolean isItemValid(int slot, ItemStack stack) { return inv.func_94041_b(slot, stack); }

    @Override public void setStackInSlot(int slot, ItemStack stack) { inv.func_70299_a(slot, stack); }

    @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.func_190926_b()) return ItemStack.field_190927_a;
        ItemStack inSlot = inv.func_70301_a(slot);
        int room;
        if (!inSlot.func_190926_b()) {
            if (inSlot.func_190916_E() >= Math.min(inSlot.func_77976_d(), getSlotLimit(slot))) return stack;
            if (!ItemHandlerHelper.canItemStacksStack(stack, inSlot)) return stack;
            if (!inv.func_94041_b(slot, stack)) return stack;
            room = Math.min(stack.func_77976_d(), getSlotLimit(slot)) - inSlot.func_190916_E();
            if (stack.func_190916_E() <= room) {
                if (!simulate) {
                    ItemStack copy = stack.func_77946_l();
                    copy.func_190917_f(inSlot.func_190916_E());
                    inv.func_70299_a(slot, copy);
                    inv.func_70296_d();
                }
                return ItemStack.field_190927_a;
            }
            stack = stack.func_77946_l();
            if (simulate) { stack.func_190918_g(room); return stack; }
            ItemStack copy = stack.func_77979_a(room);
            copy.func_190917_f(inSlot.func_190916_E());
            inv.func_70299_a(slot, copy);
            inv.func_70296_d();
            return stack;
        }
        if (!inv.func_94041_b(slot, stack)) return stack;
        room = Math.min(stack.func_77976_d(), getSlotLimit(slot));
        if (room < stack.func_190916_E()) {
            stack = stack.func_77946_l();
            if (simulate) { stack.func_190918_g(room); return stack; }
            inv.func_70299_a(slot, stack.func_77979_a(room));
            inv.func_70296_d();
            return stack;
        }
        if (!simulate) {
            inv.func_70299_a(slot, stack);
            inv.func_70296_d();
        }
        return ItemStack.field_190927_a;
    }

    @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount == 0) return ItemStack.field_190927_a;
        ItemStack inSlot = inv.func_70301_a(slot);
        if (inSlot.func_190926_b()) return ItemStack.field_190927_a;
        if (simulate) {
            if (inSlot.func_190916_E() < amount) return inSlot.func_77946_l();
            ItemStack copy = inSlot.func_77946_l();
            copy.func_190920_e(amount);
            return copy;
        }
        ItemStack out = inv.func_70298_a(slot, Math.min(inSlot.func_190916_E(), amount));
        inv.func_70296_d();
        return out;
    }
}
