// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.inventory;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class InventoryCrafting implements legacybridge.v1122.net.minecraft.inventory.IInventory {
    private final legacybridge.v1122.net.minecraft.util.NonNullList<legacybridge.v1122.net.minecraft.item.ItemStack> stackList;
    private final int inventoryWidth, inventoryHeight;
    private final legacybridge.v1122.net.minecraft.inventory.Container eventHandler;
    public InventoryCrafting(legacybridge.v1122.net.minecraft.inventory.Container c, int width, int height) { stackList = legacybridge.v1122.net.minecraft.util.NonNullList.func_191197_a(width * height, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a); eventHandler = c; inventoryWidth = width; inventoryHeight = height; }
    public int func_70302_i_() { return stackList.size(); }
    public boolean func_191420_l() { for (var s : stackList) if (!s.func_190926_b()) return false; return true; }
    public legacybridge.v1122.net.minecraft.item.ItemStack func_70301_a(int i) { return i >= func_70302_i_() || i < 0 ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : stackList.get(i); }
    /** getStackInRowAndColumn */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_70463_b(int row, int column) { return row >= 0 && row < inventoryWidth && column >= 0 && column <= inventoryHeight ? func_70301_a(row + column * inventoryWidth) : legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a; }
    public legacybridge.v1122.net.minecraft.item.ItemStack func_70304_b(int i) { legacybridge.v1122.net.minecraft.item.ItemStack s = func_70301_a(i); stackList.set(i, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a); return s; }
    public legacybridge.v1122.net.minecraft.item.ItemStack func_70298_a(int i, int count) { legacybridge.v1122.net.minecraft.item.ItemStack s = func_70301_a(i); if (s.func_190926_b() || count <= 0) return legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a; legacybridge.v1122.net.minecraft.item.ItemStack out = s.func_77979_a(count); if (eventHandler != null) eventHandler.func_75130_a(this); return out; }
    public void func_70299_a(int i, legacybridge.v1122.net.minecraft.item.ItemStack s) { stackList.set(i, s == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : s); if (eventHandler != null) eventHandler.func_75130_a(this); }
    public void func_174888_l() { stackList.clear(); }
    public int func_174923_h() { return inventoryHeight; }
    public int func_174922_i() { return inventoryWidth; }
    protected InventoryCrafting() { this(null, 0, 0); }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.util.NonNullList field_70466_a;
    // ---- added by tools/stubgen --merge
    public void func_194018_a(legacybridge.v1122.net.minecraft.client.util.RecipeItemHelper p0) {
        legacybridge.facade.Stub.hit("InventoryCrafting.func_194018_a(Lnet/minecraft/client/util/RecipeItemHelper;)V");
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.inventory.Container field_70465_c;
}
