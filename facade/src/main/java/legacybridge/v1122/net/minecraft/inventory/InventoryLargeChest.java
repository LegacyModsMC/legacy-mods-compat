package legacybridge.v1122.net.minecraft.inventory;

import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.world.ILockableContainer;
import legacybridge.v1122.net.minecraft.world.LockCode;

/** Two containers as one (a double chest): the upper one's slots first, then the lower one's. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class InventoryLargeChest implements ILockableContainer {
    private java.lang.String field_70479_a;
    public ILockableContainer field_70477_b, field_70478_c; // upper, lower
    /** A missing half is the other one again; a lock on one locks both. */
    public InventoryLargeChest(java.lang.String name, ILockableContainer upper, ILockableContainer lower) {
        field_70479_a = name;
        field_70477_b = upper == null ? lower : upper;
        field_70478_c = lower == null ? upper : lower;
        if (field_70477_b.func_174893_q_()) field_70478_c.func_174892_a(field_70477_b.func_174891_i());
        else if (field_70478_c.func_174893_q_()) field_70477_b.func_174892_a(field_70478_c.func_174891_i());
    }
    protected InventoryLargeChest() {}
    private ILockableContainer half(int slot) { return slot >= field_70477_b.func_70302_i_() ? field_70478_c : field_70477_b; }
    private int in(int slot) { int n = field_70477_b.func_70302_i_(); return slot >= n ? slot - n : slot; }
    public int func_70302_i_() { return field_70477_b.func_70302_i_() + field_70478_c.func_70302_i_(); }
    public boolean func_191420_l() { return field_70477_b.func_191420_l() && field_70478_c.func_191420_l(); }
    /** isPartOfLargeChest */
    public boolean func_90010_a(IInventory inv) { return field_70477_b == inv || field_70478_c == inv; }
    /** getName: a half's own name before the given one */
    public java.lang.String func_70005_c_() { return field_70477_b.func_145818_k_() ? field_70477_b.func_70005_c_() : field_70478_c.func_145818_k_() ? field_70478_c.func_70005_c_() : field_70479_a; }
    public boolean func_145818_k_() { return field_70477_b.func_145818_k_() || field_70478_c.func_145818_k_(); }
    public legacybridge.v1122.net.minecraft.util.text.ITextComponent func_145748_c_() {
        return func_145818_k_() ? new legacybridge.v1122.net.minecraft.util.text.TextComponentString(func_70005_c_()) : new legacybridge.v1122.net.minecraft.util.text.TextComponentTranslation(func_70005_c_(), new Object[0]);
    }
    public ItemStack func_70301_a(int slot) { return half(slot).func_70301_a(in(slot)); }
    public ItemStack func_70298_a(int slot, int count) { return half(slot).func_70298_a(in(slot), count); }
    public ItemStack func_70304_b(int slot) { return half(slot).func_70304_b(in(slot)); }
    public void func_70299_a(int slot, ItemStack stack) { half(slot).func_70299_a(in(slot), stack); }
    public int func_70297_j_() { return field_70477_b.func_70297_j_(); }
    public void func_70296_d() { field_70477_b.func_70296_d(); field_70478_c.func_70296_d(); }
    public boolean func_70300_a(EntityPlayer player) { return field_70477_b.func_70300_a(player) && field_70478_c.func_70300_a(player); }
    public void func_174889_b(EntityPlayer player) { field_70477_b.func_174889_b(player); field_70478_c.func_174889_b(player); }
    public void func_174886_c(EntityPlayer player) { field_70477_b.func_174886_c(player); field_70478_c.func_174886_c(player); }
    public boolean func_94041_b(int slot, ItemStack stack) { return half(slot).func_94041_b(in(slot), stack); }
    // getField, setField, getFieldCount: a chest has none
    public int func_174887_a_(int id) { return 0; }
    public void func_174885_b(int id, int value) {}
    public int func_174890_g() { return 0; }
    public boolean func_174893_q_() { return field_70477_b.func_174893_q_() || field_70478_c.func_174893_q_(); }
    public void func_174892_a(LockCode code) { field_70477_b.func_174892_a(code); field_70478_c.func_174892_a(code); }
    public LockCode func_174891_i() { return field_70477_b.func_174891_i(); }
    /** getGuiID */
    public java.lang.String func_174875_k() { return field_70477_b.func_174875_k(); }
    /** createContainer */
    public Container func_174876_a(legacybridge.v1122.net.minecraft.entity.player.InventoryPlayer inv, EntityPlayer player) { return new ContainerChest(inv, this, player); }
    public void func_174888_l() { field_70477_b.func_174888_l(); field_70478_c.func_174888_l(); }
}
