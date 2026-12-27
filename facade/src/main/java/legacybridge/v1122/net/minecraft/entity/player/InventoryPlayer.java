// Started as a GENERATED STUB by tools/stubgen; the storage half of 1.12.2's InventoryPlayer.
// shortcut: a bridged player's legacy inventory is its own (empty) store, not the modern player's
// items; legacy containers only use it to lay out player slots, which the modern menu replaces (D17).
// Mirror the modern inventory when a mod reads player items directly.
package legacybridge.v1122.net.minecraft.entity.player;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class InventoryPlayer implements legacybridge.v1122.net.minecraft.inventory.IInventory {
    private static final legacybridge.v1122.net.minecraft.item.ItemStack EMPTY = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
    public legacybridge.v1122.net.minecraft.util.NonNullList field_70462_a = legacybridge.v1122.net.minecraft.util.NonNullList.func_191197_a(36, EMPTY); // mainInventory
    public legacybridge.v1122.net.minecraft.util.NonNullList field_70460_b = legacybridge.v1122.net.minecraft.util.NonNullList.func_191197_a(4, EMPTY);  // armorInventory
    public legacybridge.v1122.net.minecraft.util.NonNullList field_184439_c = legacybridge.v1122.net.minecraft.util.NonNullList.func_191197_a(1, EMPTY); // offHandInventory
    public int field_70461_c;                                                               // currentItem
    public legacybridge.v1122.net.minecraft.entity.player.EntityPlayer field_70458_d;                                     // player
    private legacybridge.v1122.net.minecraft.item.ItemStack field_70457_g = EMPTY;                                        // itemStack (held by the cursor)

    public InventoryPlayer(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { this.field_70458_d = player; }
    protected InventoryPlayer() {}

    private legacybridge.v1122.net.minecraft.util.NonNullList list(int[] index) {
        if (index[0] < 36) return field_70462_a;
        index[0] -= 36;
        if (index[0] < 4) return field_70460_b;
        index[0] -= 4;
        return index[0] < 1 ? field_184439_c : null;
    }

    /** getCurrentItem */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_70448_g() { return field_70461_c >= 0 && field_70461_c < 9 ? (legacybridge.v1122.net.minecraft.item.ItemStack) field_70462_a.get(field_70461_c) : EMPTY; }
    /** addItemStackToInventory: into the first empty main slot. shortcut: doesn't merge into partial stacks. */
    public boolean func_70441_a(legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        if (stack.func_190926_b()) return false;
        for (int i = 0; i < 36; i++) if (((legacybridge.v1122.net.minecraft.item.ItemStack) field_70462_a.get(i)).func_190926_b()) { field_70462_a.set(i, stack.func_77946_l()); stack.func_190920_e(0); return true; }
        return false;
    }
    public void func_70299_a(int index, legacybridge.v1122.net.minecraft.item.ItemStack stack) { int[] i = {index}; var l = list(i); if (l != null) l.set(i[0], stack == null ? EMPTY : stack); }
    public int func_70302_i_() { return 41; }
    public legacybridge.v1122.net.minecraft.item.ItemStack func_70301_a(int index) { int[] i = {index}; var l = list(i); return l == null ? EMPTY : (legacybridge.v1122.net.minecraft.item.ItemStack) l.get(i[0]); }
    public legacybridge.v1122.net.minecraft.item.ItemStack func_70298_a(int index, int count) {
        legacybridge.v1122.net.minecraft.item.ItemStack s = func_70301_a(index);
        if (s.func_190926_b() || count <= 0) return EMPTY;
        legacybridge.v1122.net.minecraft.item.ItemStack out = s.func_77979_a(count);
        if (s.func_190926_b()) func_70299_a(index, EMPTY);
        return out;
    }
    public legacybridge.v1122.net.minecraft.item.ItemStack func_70304_b(int index) { legacybridge.v1122.net.minecraft.item.ItemStack s = func_70301_a(index); func_70299_a(index, EMPTY); return s; }
    public java.lang.String func_70005_c_() { return "container.inventory"; }
    /** getDisplayName (Tinkers' GUIs read it for the player-inventory title) */
    public legacybridge.v1122.net.minecraft.util.text.ITextComponent func_145748_c_() { return new legacybridge.v1122.net.minecraft.util.text.TextComponentTranslation("container.inventory", new Object[0]); }
    public int func_70297_j_() { return 64; }
    public void func_70296_d() {}
    public boolean func_70300_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) { return true; }
    /** armorItemInSlot */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_70440_f(int slot) { return (legacybridge.v1122.net.minecraft.item.ItemStack) field_70460_b.get(slot); }
    /** setItemStack (cursor) */
    public void func_70437_b(legacybridge.v1122.net.minecraft.item.ItemStack stack) { field_70457_g = stack; }
    /** getItemStack (cursor) */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_70445_o() { return field_70457_g; }
    /** getHotbarSize */
    public static int func_70451_h() { return 9; }
    /** getFirstEmptyStack */
    public int func_70447_i() {
        for (int i = 0; i < field_70462_a.size(); i++) if (func_70301_a(i).func_190926_b()) return i;
        return -1;
    }
    /** isHotbar */
    public static boolean func_184435_e(int p0) { return p0 >= 0 && p0 < 9; }
    /** deleteStack: that very stack */
    public void func_184437_d(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        for (var l : new legacybridge.v1122.net.minecraft.util.NonNullList[] {field_70462_a, field_70460_b, field_184439_c})
            for (int i = 0; i < l.size(); i++) if (l.get(i) == p0) { l.set(i, EMPTY); return; }
    }
    /** placeItemBackInInventory: into the real inventory, dropped at the player's feet when full (a mod's fake player: its own, or dropped) */
    public void func_191975_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.item.ItemStack p1) {
        if (p0.field_72995_K || p1 == null || p1.func_190926_b()) return;
        if (field_70458_d instanceof legacybridge.facade.world.BridgedPlayer bp && legacybridge.facade.backend.Backend.Holder.get().giveItem(bp.legacyBridgeId(), p1)) { p1.func_190920_e(0); return; }
        if (!func_70441_a(p1)) field_70458_d.func_71019_a(p1, false);
    }
    // shortcut: does nothing: this inventory is a copy outside a synced call, dropping it would duplicate the items
    public void func_70436_m() {
        legacybridge.facade.Stub.hit("InventoryPlayer.func_70436_m()V");
    }
    /** hasItemStack: that item and damage anywhere in it */
    public boolean func_70431_c(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        for (int i = 0; i < func_70302_i_(); i++) if (func_70301_a(i).func_77969_a(p0)) return true;
        return false;
    }
    // ---- added by tools/stubgen --merge
    public int func_194015_p() {
        legacybridge.facade.Stub.hit("InventoryPlayer.func_194015_p()I");
        return 0;
    }
}
