package legacybridge.v1122.net.minecraft.inventory;

import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.item.crafting.IRecipe;

public class InventoryCraftResult implements IInventory {
    // 1.12.2's crafting result: one slot, and the recipe that made it
    private IRecipe field_193057_b; // recipeUsed
    public InventoryCraftResult() { legacyBridgeItems = legacybridge.v1122.net.minecraft.util.NonNullList.func_191197_a(1, ItemStack.field_190927_a); }
    @Override public String func_70005_c_() { return "Result"; }
    @Override public boolean func_145818_k_() { return false; }
    @Override public legacybridge.v1122.net.minecraft.util.text.ITextComponent func_145748_c_() { return new legacybridge.v1122.net.minecraft.util.text.TextComponentString(func_70005_c_()); }
    /** setRecipeUsed */ public void func_193056_a(IRecipe r) { field_193057_b = r; }
    /** getRecipeUsed */ public IRecipe func_193055_i() { return field_193057_b; }
    protected final legacybridge.v1122.net.minecraft.util.NonNullList<ItemStack> legacyBridgeItems;
    @Override public int func_70302_i_() { return legacyBridgeItems.size(); }
    @Override public boolean func_191420_l() { for (var s : legacyBridgeItems) if (!s.func_190926_b()) return false; return true; }
    @Override public ItemStack func_70301_a(int i) { return i >= 0 && i < legacyBridgeItems.size() ? legacyBridgeItems.get(i) : ItemStack.field_190927_a; }
    @Override public ItemStack func_70298_a(int i, int n) {
        var s = func_70301_a(i);
        if (s.func_190926_b() || n <= 0) return ItemStack.field_190927_a;
        var out = s.func_77979_a(n);
        func_70296_d();
        return out;
    }
    @Override public ItemStack func_70304_b(int i) { var s = func_70301_a(i); if (i >= 0 && i < legacyBridgeItems.size()) legacyBridgeItems.set(i, ItemStack.field_190927_a); return s; }
    @Override public void func_70299_a(int i, ItemStack s) { if (i >= 0 && i < legacyBridgeItems.size()) { legacyBridgeItems.set(i, s == null ? ItemStack.field_190927_a : s); func_70296_d(); } }
    @Override public int func_70297_j_() { return 64; }
    @Override public void func_70296_d() {}
    @Override public boolean func_70300_a(EntityPlayer p) { return true; }
    @Override public void func_174889_b(EntityPlayer p) {}
    @Override public void func_174886_c(EntityPlayer p) {}
    @Override public boolean func_94041_b(int i, ItemStack s) { return true; }
    @Override public int func_174887_a_(int id) { return 0; }
    @Override public void func_174885_b(int id, int v) {}
    @Override public int func_174890_g() { return 0; }
    @Override public void func_174888_l() { for (int i = 0; i < legacyBridgeItems.size(); i++) legacyBridgeItems.set(i, ItemStack.field_190927_a); }
}
