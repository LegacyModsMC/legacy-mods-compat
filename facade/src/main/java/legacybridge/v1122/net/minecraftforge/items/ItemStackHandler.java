package legacybridge.v1122.net.minecraftforge.items;

import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.util.NonNullList;

/** Forge 1.12.2's ItemStackHandler: a list of stacks behind IItemHandler, saved as {Size, Items:[{Slot, ...stack}]}. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemStackHandler implements IItemHandler, IItemHandlerModifiable, legacybridge.v1122.net.minecraftforge.common.util.INBTSerializable {
    protected NonNullList<ItemStack> stacks;

    public ItemStackHandler() { this(1); }
    public ItemStackHandler(int size) { stacks = NonNullList.func_191197_a(size, ItemStack.field_190927_a); }
    public ItemStackHandler(NonNullList<ItemStack> stacks) { this.stacks = stacks; }

    public void setSize(int size) { stacks = NonNullList.func_191197_a(size, ItemStack.field_190927_a); }
    public void setStackInSlot(int slot, ItemStack stack) { validateSlotIndex(slot); stacks.set(slot, stack); onContentsChanged(slot); }
    public int getSlots() { return stacks.size(); }
    public ItemStack getStackInSlot(int slot) { validateSlotIndex(slot); return stacks.get(slot); }

    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.func_190926_b()) return ItemStack.field_190927_a;
        if (!isItemValid(slot, stack)) return stack;
        validateSlotIndex(slot);
        ItemStack existing = stacks.get(slot);
        int limit = getStackLimit(slot, stack);
        if (!existing.func_190926_b()) {
            if (!ItemHandlerHelper.canItemStacksStack(stack, existing)) return stack;
            limit -= existing.func_190916_E();
        }
        if (limit <= 0) return stack;
        boolean reachedLimit = stack.func_190916_E() > limit;
        if (!simulate) {
            if (existing.func_190926_b()) stacks.set(slot, reachedLimit ? ItemHandlerHelper.copyStackWithSize(stack, limit) : stack);
            else existing.func_190917_f(reachedLimit ? limit : stack.func_190916_E());
            onContentsChanged(slot);
        }
        return reachedLimit ? ItemHandlerHelper.copyStackWithSize(stack, stack.func_190916_E() - limit) : ItemStack.field_190927_a;
    }

    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount == 0) return ItemStack.field_190927_a;
        validateSlotIndex(slot);
        ItemStack existing = stacks.get(slot);
        if (existing.func_190926_b()) return ItemStack.field_190927_a;
        int toExtract = Math.min(amount, existing.func_77976_d());
        if (existing.func_190916_E() <= toExtract) {
            if (!simulate) { stacks.set(slot, ItemStack.field_190927_a); onContentsChanged(slot); }
            return existing;
        }
        if (!simulate) { stacks.set(slot, ItemHandlerHelper.copyStackWithSize(existing, existing.func_190916_E() - toExtract)); onContentsChanged(slot); }
        return ItemHandlerHelper.copyStackWithSize(existing, toExtract);
    }

    public int getSlotLimit(int slot) { return 64; }
    protected int getStackLimit(int slot, ItemStack stack) { return Math.min(getSlotLimit(slot), stack.func_77976_d()); }
    public boolean isItemValid(int slot, ItemStack stack) { return true; }

    public NBTTagCompound serializeNBT() {
        var items = new legacybridge.v1122.net.minecraft.nbt.NBTTagList();
        for (int i = 0; i < stacks.size(); i++)
            if (!stacks.get(i).func_190926_b()) {
                var tag = new NBTTagCompound();
                tag.func_74768_a("Slot", i);
                stacks.get(i).func_77955_b(tag);
                items.func_74742_a(tag);
            }
        var nbt = new NBTTagCompound();
        nbt.func_74782_a("Items", items);
        nbt.func_74768_a("Size", stacks.size());
        return nbt;
    }
    public void deserializeNBT(NBTTagCompound nbt) {
        setSize(nbt.func_74764_b("Size") ? nbt.func_74762_e("Size") : stacks.size());
        var items = nbt.func_150295_c("Items", 10);
        for (int i = 0; i < items.func_74745_c(); i++) {
            var tag = items.func_150305_b(i);
            int slot = tag.func_74762_e("Slot");
            if (slot >= 0 && slot < stacks.size()) stacks.set(slot, new ItemStack(tag));
        }
        onLoad();
    }
    /** the bridge's erased INBTSerializable.deserializeNBT(NBTBase) */
    public void deserializeNBT(legacybridge.v1122.net.minecraft.nbt.NBTBase nbt) { deserializeNBT((NBTTagCompound) nbt); }

    protected void validateSlotIndex(int slot) {
        if (slot < 0 || slot >= stacks.size()) throw new RuntimeException("Slot " + slot + " not in valid range - [0," + stacks.size() + ")");
    }
    protected void onLoad() {}
    protected void onContentsChanged(int slot) {}
}
