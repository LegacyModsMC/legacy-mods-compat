package legacybridge.v1122.net.minecraft.inventory;

import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.util.NonNullList;

public class InventoryCrafting implements IInventory {
    private final NonNullList<ItemStack> stackList;
    private final int inventoryWidth, inventoryHeight;
    private final Container eventHandler;
    public InventoryCrafting(Container c, int width, int height) { stackList = NonNullList.func_191197_a(width * height, ItemStack.field_190927_a); eventHandler = c; inventoryWidth = width; inventoryHeight = height; }
    public int func_70302_i_() { return stackList.size(); }
    public boolean func_191420_l() { for (var s : stackList) if (!s.func_190926_b()) return false; return true; }
    public ItemStack func_70301_a(int i) { return i >= func_70302_i_() || i < 0 ? ItemStack.field_190927_a : stackList.get(i); }
    /** getStackInRowAndColumn */
    public ItemStack func_70463_b(int row, int column) { return row >= 0 && row < inventoryWidth && column >= 0 && column <= inventoryHeight ? func_70301_a(row + column * inventoryWidth) : ItemStack.field_190927_a; }
    public ItemStack func_70304_b(int i) { ItemStack s = func_70301_a(i); stackList.set(i, ItemStack.field_190927_a); return s; }
    public ItemStack func_70298_a(int i, int count) { ItemStack s = func_70301_a(i); if (s.func_190926_b() || count <= 0) return ItemStack.field_190927_a; ItemStack out = s.func_77979_a(count); if (eventHandler != null) eventHandler.func_75130_a(this); return out; }
    public void func_70299_a(int i, ItemStack s) { stackList.set(i, s == null ? ItemStack.field_190927_a : s); if (eventHandler != null) eventHandler.func_75130_a(this); }
    public void func_174888_l() { stackList.clear(); }
    public int func_174923_h() { return inventoryHeight; }
    public int func_174922_i() { return inventoryWidth; }
    protected InventoryCrafting() { this(null, 0, 0); }
    public NonNullList field_70466_a;
    public Container field_70465_c;
}
