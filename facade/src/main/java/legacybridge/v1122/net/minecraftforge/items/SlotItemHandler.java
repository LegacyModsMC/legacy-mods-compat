package legacybridge.v1122.net.minecraftforge.items;

import legacybridge.v1122.net.minecraft.item.ItemStack;

/** Forge 1.12.2's SlotItemHandler: a window slot over one slot of an IItemHandler (no IInventory behind it). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SlotItemHandler extends legacybridge.v1122.net.minecraft.inventory.Slot {
    private static final legacybridge.v1122.net.minecraft.inventory.IInventory EMPTY_INVENTORY = new legacybridge.v1122.net.minecraft.inventory.InventoryBasic("[Null]", true, 0);
    private final IItemHandler itemHandler;
    private final int index;

    public SlotItemHandler(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
        super(EMPTY_INVENTORY, index, xPosition, yPosition);
        this.itemHandler = itemHandler;
        this.index = index;
    }
    protected SlotItemHandler() { this(null, 0, 0, 0); }

    public IItemHandler getItemHandler() { return itemHandler; }
    @Override public boolean func_75214_a(ItemStack stack) { return !stack.func_190926_b() && itemHandler.isItemValid(index, stack); }
    @Override public ItemStack func_75211_c() { return itemHandler.getStackInSlot(index); }
    @Override public void func_75215_d(ItemStack stack) { ((IItemHandlerModifiable) itemHandler).setStackInSlot(index, stack); func_75218_e(); }
    @Override public void func_75218_e() {}
    @Override public int func_75219_a() { return itemHandler.getSlotLimit(index); }
    @Override public int func_178170_b(ItemStack stack) {
        ItemStack maxAdd = stack.func_77946_l();
        int maxInput = stack.func_77976_d();
        maxAdd.func_190920_e(maxInput);
        ItemStack current = itemHandler.getStackInSlot(index);
        ItemStack remainder = itemHandler.insertItem(index, maxAdd, true);
        int current2 = current.func_190926_b() ? 0 : current.func_190916_E();
        int added = maxInput - (remainder.func_190926_b() ? 0 : remainder.func_190916_E());
        return current2 + added;
    }
    @Override public boolean func_82869_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { return !itemHandler.extractItem(index, 1, true).func_190926_b(); }
    @Override public ItemStack func_75209_a(int amount) { return itemHandler.extractItem(index, amount, false); }
    @Override public boolean func_75217_a(legacybridge.v1122.net.minecraft.inventory.IInventory inv, int idx) { return false; }
}
