// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.inventory;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class InventoryCraftResult implements legacybridge.v1122.net.minecraft.inventory.IInventory {
    // 1.12.2's crafting result: one slot, and the recipe that made it
    private legacybridge.v1122.net.minecraft.item.crafting.IRecipe field_193057_b; // recipeUsed
    public InventoryCraftResult() { legacyBridgeItems = legacybridge.v1122.net.minecraft.util.NonNullList.func_191197_a(1, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a); }
    @Override public String func_70005_c_() { return "Result"; }
    @Override public boolean func_145818_k_() { return false; }
    @Override public legacybridge.v1122.net.minecraft.util.text.ITextComponent func_145748_c_() { return new legacybridge.v1122.net.minecraft.util.text.TextComponentString(func_70005_c_()); }
    /** setRecipeUsed */ public void func_193056_a(legacybridge.v1122.net.minecraft.item.crafting.IRecipe r) { field_193057_b = r; }
    /** getRecipeUsed */ public legacybridge.v1122.net.minecraft.item.crafting.IRecipe func_193055_i() { return field_193057_b; }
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
    @Override public void func_70296_d() {}
    @Override public boolean func_70300_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) { return true; }
    @Override public void func_174889_b(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) {}
    @Override public void func_174886_c(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) {}
    @Override public boolean func_94041_b(int i, legacybridge.v1122.net.minecraft.item.ItemStack s) { return true; }
    @Override public int func_174887_a_(int id) { return 0; }
    @Override public void func_174885_b(int id, int v) {}
    @Override public int func_174890_g() { return 0; }
    @Override public void func_174888_l() { for (int i = 0; i < legacyBridgeItems.size(); i++) legacyBridgeItems.set(i, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a); }
}
