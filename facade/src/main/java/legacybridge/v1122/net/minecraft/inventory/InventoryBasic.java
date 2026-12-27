// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.inventory;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class InventoryBasic implements legacybridge.v1122.net.minecraft.inventory.IInventory {
    // 1.12.2's plain inventory: a fixed list of stacks with a name
    private String field_70483_a;      // inventoryTitle
    private boolean field_70481_b;     // hasCustomName
    public InventoryBasic(java.lang.String title, boolean customName, int size) {
        field_70483_a = title; field_70481_b = customName;
        legacyBridgeItems = legacybridge.v1122.net.minecraft.util.NonNullList.func_191197_a(size, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a);
    }
    protected InventoryBasic() { this("", false, 0); }
    @Override public String func_70005_c_() { return field_70483_a; }
    @Override public boolean func_145818_k_() { return field_70481_b; }
    @Override public legacybridge.v1122.net.minecraft.util.text.ITextComponent func_145748_c_() { return field_70481_b ? new legacybridge.v1122.net.minecraft.util.text.TextComponentString(field_70483_a) : new legacybridge.v1122.net.minecraft.util.text.TextComponentTranslation(field_70483_a, new Object[0]); }
    protected final legacybridge.v1122.net.minecraft.util.NonNullList<legacybridge.v1122.net.minecraft.item.ItemStack> legacyBridgeItems;
    @Override public int func_70302_i_() { return legacyBridgeItems.size(); }
    @Override public boolean func_191420_l() { for (var s : legacyBridgeItems) if (!s.func_190926_b()) return false; return true; }
    @Override public legacybridge.v1122.net.minecraft.item.ItemStack func_70301_a(int i) { return i >= 0 && i < legacyBridgeItems.size() ? legacyBridgeItems.get(i) : legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a; }
    @Override public legacybridge.v1122.net.minecraft.item.ItemStack func_70298_a(int i, int n) {
        var s = func_70301_a(i);
        if (s.func_190926_b() || n <= 0) return legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        var out = s.func_77979_a(n);
        func_70296_d();
        return out;
    }
    @Override public legacybridge.v1122.net.minecraft.item.ItemStack func_70304_b(int i) { var s = func_70301_a(i); if (i >= 0 && i < legacyBridgeItems.size()) legacyBridgeItems.set(i, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a); return s; }
    @Override public void func_70299_a(int i, legacybridge.v1122.net.minecraft.item.ItemStack s) { if (i >= 0 && i < legacyBridgeItems.size()) { legacyBridgeItems.set(i, s == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : s); func_70296_d(); } }
    @Override public int func_70297_j_() { return 64; }
    @Override public void func_70296_d() { for (var l : legacyBridgeListeners) l.func_76316_a(this); }
    @Override public boolean func_70300_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) { return true; }
    @Override public void func_174889_b(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) {}
    @Override public void func_174886_c(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) {}
    @Override public boolean func_94041_b(int i, legacybridge.v1122.net.minecraft.item.ItemStack s) { return true; }
    @Override public int func_174887_a_(int id) { return 0; }
    @Override public void func_174885_b(int id, int v) {}
    @Override public int func_174890_g() { return 0; }
    @Override public void func_174888_l() { for (int i = 0; i < legacyBridgeItems.size(); i++) legacyBridgeItems.set(i, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a); }
    /** addInventoryChangeListener */
    public void func_110134_a(legacybridge.v1122.net.minecraft.inventory.IInventoryChangedListener p0) { legacyBridgeListeners.add(p0); }
    private final java.util.List<IInventoryChangedListener> legacyBridgeListeners = new java.util.ArrayList<>();
}
