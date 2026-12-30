// Started as a GENERATED STUB by tools/stubgen; the parts of 1.12.2's Container the bridge uses (D17).
// The modern menu wrapping it (legacybridge.backend.LegacyMenu) handles clicks, or hands them to slotClick when the mod's container overrides it.
package legacybridge.v1122.net.minecraft.inventory;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class Container {
    public legacybridge.v1122.net.minecraft.util.NonNullList field_75153_a = legacybridge.v1122.net.minecraft.util.NonNullList.func_191196_a(); // inventoryItemStacks
    public java.util.List field_75151_b = new java.util.ArrayList();             // inventorySlots
    public int field_75152_c;                                                      // windowId
    public java.util.List field_75149_d = new java.util.ArrayList();             // listeners

    public Container() {}

    /** addSlotToContainer */
    protected legacybridge.v1122.net.minecraft.inventory.Slot func_75146_a(legacybridge.v1122.net.minecraft.inventory.Slot slot) {
        slot.field_75222_d = field_75151_b.size();
        field_75151_b.add(slot);
        field_75153_a.add(legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a);
        return slot;
    }
    /** addListener */
    public void func_75132_a(legacybridge.v1122.net.minecraft.inventory.IContainerListener l) { if (!field_75149_d.contains(l)) field_75149_d.add(l); }
    /** detectAndSendChanges. shortcut: tracks stacks only, listeners aren't told; the modern menu syncs slots itself. */
    public void func_75142_b() {
        for (int i = 0; i < field_75151_b.size(); i++) {
            legacybridge.v1122.net.minecraft.item.ItemStack now = ((legacybridge.v1122.net.minecraft.inventory.Slot) field_75151_b.get(i)).func_75211_c();
            if (!legacybridge.v1122.net.minecraft.item.ItemStack.func_77989_b((legacybridge.v1122.net.minecraft.item.ItemStack) field_75153_a.get(i), now)) field_75153_a.set(i, now.func_190926_b() ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : now.func_77946_l());
        }
    }
    /** getSlotFromInventory */
    public legacybridge.v1122.net.minecraft.inventory.Slot func_75147_a(legacybridge.v1122.net.minecraft.inventory.IInventory inv, int index) {
        for (Object o : field_75151_b) if (((legacybridge.v1122.net.minecraft.inventory.Slot) o).func_75217_a(inv, index)) return (legacybridge.v1122.net.minecraft.inventory.Slot) o;
        return null;
    }
    /** getSlot */
    public legacybridge.v1122.net.minecraft.inventory.Slot func_75139_a(int i) { return (legacybridge.v1122.net.minecraft.inventory.Slot) field_75151_b.get(i); }
    /** transferStackInSlot */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_82846_b(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p, int i) { return legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a; }
    public int field_94535_f, field_94536_g; // field_94535_f, dragEvent
    public final java.util.Set<Slot> field_94537_h = new java.util.LinkedHashSet<>(); // field_94537_h

    /**
     * slotClick with 1.12.2's rules, for windows that override it and call super (ghost slots, "not the bag you have open"): the modern menu
     * hands those clicks over (LegacyMenu.clicked) with the player's inventory and cursor filled in. Other windows' clicks stay the modern menu's.
     */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_184996_a(int id, int button, legacybridge.v1122.net.minecraft.inventory.ClickType type, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) {
        var none = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        var inv = player.field_71071_by;
        if (type == ClickType.QUICK_CRAFT) { drag(id, button, player); return none; }
        if (field_94536_g != 0) { func_94533_d(); return none; }
        Slot slot = id >= 0 && id < field_75151_b.size() ? func_75139_a(id) : null;
        if (slot == null) {
            if (id == -999 && (type == ClickType.PICKUP || type == ClickType.QUICK_MOVE) && (button == 0 || button == 1) && !inv.func_70445_o().func_190926_b()) {
                if (button == 1) player.func_71019_a(inv.func_70445_o().func_77979_a(1), true);
                else { player.func_71019_a(inv.func_70445_o(), true); inv.func_70437_b(none); }
            }
            return none;
        }
        var before = slot.func_75216_d() ? slot.func_75211_c().func_77946_l() : none;
        switch (type) {
            case PICKUP -> { if (button == 0 || button == 1) { pickUp(slot, button == 1, player); return before; } }
            case QUICK_MOVE -> {
                if (button != 0 && button != 1 || !slot.func_82869_a(player)) return none;
                var result = none;
                for (var moved = func_82846_b(player, id); !moved.func_190926_b(); moved = func_82846_b(player, id)) {
                    result = moved.func_77946_l();
                    if (!legacybridge.v1122.net.minecraft.item.ItemStack.func_179545_c(slot.func_75211_c(), moved)) break; // again while the slot refills with the same (a crafting result)
                }
                return result;
            }
            case SWAP -> { if (button >= 0 && button < 9) swap(slot, button, player); }
            case CLONE -> {
                if (!player.field_71075_bZ.field_75098_d || !inv.func_70445_o().func_190926_b() || before.func_190926_b()) return none;
                before.func_190920_e(before.func_77976_d());
                inv.func_70437_b(before);
            }
            case THROW -> {
                if (!inv.func_70445_o().func_190926_b() || before.func_190926_b() || !slot.func_82869_a(player)) return none;
                var out = slot.func_75209_a(button == 0 ? 1 : before.func_190916_E());
                slot.func_190901_a(player, out);
                player.func_71019_a(out, true);
            }
            case PICKUP_ALL -> gather(slot, button != 0, player);
        }
        return none;
    }

    private static boolean same(legacybridge.v1122.net.minecraft.item.ItemStack a, legacybridge.v1122.net.minecraft.item.ItemStack b) {
        return a.func_77969_a(b) && legacybridge.v1122.net.minecraft.item.ItemStack.func_77970_a(a, b);
    }

    private void pickUp(Slot slot, boolean right, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) {
        var none = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        var inv = player.field_71071_by;
        var in = slot.func_75211_c();
        var held = inv.func_70445_o();
        if (in.func_190926_b()) {
            if (!held.func_190926_b() && slot.func_75214_a(held)) slot.func_75215_d(held.func_77979_a(Math.min(right ? 1 : held.func_190916_E(), slot.func_178170_b(held))));
        } else if (slot.func_82869_a(player)) {
            if (held.func_190926_b()) {
                int n = in.func_190916_E();
                inv.func_70437_b(slot.func_75209_a(right ? (n + 1) / 2 : n));
                if (in.func_190926_b()) slot.func_75215_d(none);
                slot.func_190901_a(player, inv.func_70445_o());
            } else if (slot.func_75214_a(held)) {
                if (same(in, held)) {
                    int n = Math.min(right ? 1 : held.func_190916_E(), Math.min(slot.func_178170_b(held), held.func_77976_d()) - in.func_190916_E());
                    if (n > 0) { held.func_190918_g(n); in.func_190917_f(n); }
                } else if (held.func_190916_E() <= slot.func_178170_b(held)) { slot.func_75215_d(held); inv.func_70437_b(in); }
            } else if (same(in, held) && in.func_190916_E() + held.func_190916_E() <= held.func_77976_d()) { // an output slot: onto the stack in hand
                int n = in.func_190916_E();
                held.func_190917_f(n);
                if (slot.func_75209_a(n).func_190926_b()) slot.func_75215_d(none);
                slot.func_190901_a(player, held);
            }
        }
        slot.func_75218_e();
    }

    private void swap(Slot slot, int hotbar, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) {
        var none = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        var inv = player.field_71071_by;
        var bar = inv.func_70301_a(hotbar);
        var in = slot.func_75211_c();
        if (bar.func_190926_b()) {
            if (in.func_190926_b() || !slot.func_82869_a(player)) return;
            inv.func_70299_a(hotbar, in);
            slot.func_190900_b(in.func_190916_E());
            slot.func_75215_d(none);
            slot.func_190901_a(player, in);
            return;
        }
        if (!slot.func_75214_a(bar) || !in.func_190926_b() && !slot.func_82869_a(player)) return;
        boolean all = bar.func_190916_E() <= slot.func_178170_b(bar);
        slot.func_75215_d(all ? bar : bar.func_77979_a(slot.func_178170_b(bar)));
        if (all) inv.func_70299_a(hotbar, in);
        if (in.func_190926_b()) return;
        slot.func_190901_a(player, in);
        if (!all && !inv.func_70441_a(in)) player.func_71019_a(in, true);
    }

    /** Double click: the stack in hand fills up from every slot, part stacks first. */
    private void gather(Slot clicked, boolean backwards, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) {
        var held = player.field_71071_by.func_70445_o();
        if (held.func_190926_b() || clicked.func_75216_d() && clicked.func_82869_a(player)) return;
        for (int pass = 0; pass < 2; pass++)
            for (int k = 0; k < field_75151_b.size() && held.func_190916_E() < held.func_77976_d(); k++) {
                Slot s = func_75139_a(backwards ? field_75151_b.size() - 1 - k : k);
                var in = s.func_75211_c();
                if (in.func_190926_b() || !same(in, held) || !s.func_82869_a(player) || !func_94530_a(held, s)) continue;
                if (pass == 0 && in.func_190916_E() == in.func_77976_d()) continue;
                var taken = s.func_75209_a(Math.min(held.func_77976_d() - held.func_190916_E(), in.func_190916_E()));
                held.func_190917_f(taken.func_190916_E());
                if (!s.func_75216_d()) s.func_75215_d(legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a);
                s.func_190901_a(player, taken);
            }
        func_75142_b();
    }

    /** Dragging a stack over slots: start (0), each slot (1), end (2). */
    private void drag(int id, int event, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) {
        int phase = func_94532_c(event), was = field_94536_g;
        var held = player.field_71071_by.func_70445_o();
        field_94536_g = phase;
        if (held.func_190926_b() || phase != was && !(was == 1 && phase == 2)) { func_94533_d(); return; }
        if (phase == 0) {
            field_94535_f = func_94529_b(event);
            if (!func_180610_a(field_94535_f, player)) { func_94533_d(); return; }
            field_94536_g = 1;
            field_94537_h.clear();
        } else if (phase == 1) {
            Slot s = id >= 0 && id < field_75151_b.size() ? func_75139_a(id) : null;
            if (s != null && draggable(s, held) && (field_94535_f == 2 || held.func_190916_E() > field_94537_h.size())) field_94537_h.add(s);
        } else {
            var each = held.func_77946_l();
            int left = held.func_190916_E();
            for (Slot s : field_94537_h) {
                if (!draggable(s, held) || field_94535_f != 2 && held.func_190916_E() < field_94537_h.size()) continue;
                int in = s.func_75216_d() ? s.func_75211_c().func_190916_E() : 0;
                var put = each.func_77946_l();
                func_94525_a(field_94537_h, field_94535_f, put, in);
                put.func_190920_e(Math.min(put.func_190916_E(), Math.min(put.func_77976_d(), s.func_178170_b(put))));
                left -= put.func_190916_E() - in;
                s.func_75215_d(put);
            }
            if (!field_94537_h.isEmpty()) { each.func_190920_e(left); player.field_71071_by.func_70437_b(each); }
            func_94533_d();
        }
    }
    private boolean draggable(Slot s, legacybridge.v1122.net.minecraft.item.ItemStack held) { return func_94527_a(s, held, true) && s.func_75214_a(held) && func_94531_b(s); }

    /** extractDragMode */
    public static int func_94529_b(int event) { return event >> 2 & 3; }
    /** getDragEvent */
    public static int func_94532_c(int event) { return event & 3; }
    /** isValidDragMode: the third (whole stacks) is creative's */
    public static boolean func_180610_a(int mode, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { return mode == 0 || mode == 1 || mode == 2 && player.field_71075_bZ.field_75098_d; }
    /** resetDrag */
    protected void func_94533_d() { field_94536_g = 0; field_94537_h.clear(); }
    /** canAddItemToSlot */
    public static boolean func_94527_a(Slot slot, legacybridge.v1122.net.minecraft.item.ItemStack stack, boolean alone) {
        if (slot == null || !slot.func_75216_d()) return true;
        var in = slot.func_75211_c();
        return same(stack, in) && in.func_190916_E() + (alone ? 0 : stack.func_190916_E()) <= stack.func_77976_d();
    }
    /** computeStackSize */
    public static void func_94525_a(java.util.Set slots, int mode, legacybridge.v1122.net.minecraft.item.ItemStack stack, int already) {
        stack.func_190920_e(already + (mode == 0 ? stack.func_190916_E() / slots.size() : mode == 1 ? 1 : stack.func_77976_d()));
    }
    /** canMergeSlot */
    public boolean func_94530_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.inventory.Slot slot) { return true; }
    /** onContainerClosed: the held stack is the modern menu's. */
    public void func_75134_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) {}
    /** onCraftMatrixChanged */
    public void func_75130_a(legacybridge.v1122.net.minecraft.inventory.IInventory inv) { func_75142_b(); }
    /** updateProgressBar */
    public void func_75137_b(int id, int data) {}
    /** canInteractWith */
    public boolean func_75145_c(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) { return true; }
    /** mergeItemStack: onto equal stacks first, then into an empty slot (mods' transferStackInSlot). */
    protected boolean func_75135_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, int start, int end, boolean reverse) {
        boolean moved = false;
        for (int n = start; n < end && !stack.func_190926_b() && stack.func_77985_e(); n++) {
            var slot = func_75139_a(reverse ? end - 1 - (n - start) : n);
            var in = slot.func_75211_c();
            if (in.func_190926_b() || in.func_77973_b() != stack.func_77973_b() || in.func_77960_j() != stack.func_77960_j()
                    || !java.util.Objects.equals(in.func_77978_p(), stack.func_77978_p())) continue;
            int fits = Math.min(stack.func_190916_E(), Math.min(slot.func_75219_a(), stack.func_77976_d()) - in.func_190916_E());
            if (fits <= 0) continue;
            in.func_190920_e(in.func_190916_E() + fits);
            stack.func_190918_g(fits);
            slot.func_75218_e();
            moved = true;
        }
        for (int n = start; n < end && !stack.func_190926_b(); n++) {
            var slot = func_75139_a(reverse ? end - 1 - (n - start) : n);
            if (slot.func_75216_d() || !slot.func_75214_a(stack)) continue;
            slot.func_75215_d(stack.func_77979_a(Math.min(stack.func_190916_E(), slot.func_75219_a())));
            slot.func_75218_e();
            return true;
        }
        return moved;
    }
    /** getInventory: the stacks in the slots */
    public legacybridge.v1122.net.minecraft.util.NonNullList func_75138_a() {
        legacybridge.v1122.net.minecraft.util.NonNullList out = legacybridge.v1122.net.minecraft.util.NonNullList.func_191196_a();
        for (Object o : field_75151_b) out.add(((Slot) o).func_75211_c());
        return out;
    }
    /** putStackInSlot */
    public void func_75141_a(int p0, legacybridge.v1122.net.minecraft.item.ItemStack p1) { func_75139_a(p0).func_75215_d(p1); }
    /** setAll */
    public void func_190896_a(java.util.List p0) { for (int i = 0; i < p0.size(); i++) func_75139_a(i).func_75215_d((legacybridge.v1122.net.minecraft.item.ItemStack) p0.get(i)); }
    /** calcRedstone */
    public static int func_178144_a(legacybridge.v1122.net.minecraft.tileentity.TileEntity p0) { return p0 instanceof IInventory inv ? func_94526_b(inv) : 0; }
    protected void func_192389_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p1, legacybridge.v1122.net.minecraft.inventory.InventoryCrafting p2, legacybridge.v1122.net.minecraft.inventory.InventoryCraftResult p3) {
        // slotChangedCraftingGrid: the matching recipe's result into the result slot (server side). shortcut: no recipe-book gating, no SPacketSetSlot (the menu sync reads the slot)
        if (p0.field_72995_K) return;
        var r = legacybridge.v1122.net.minecraft.item.crafting.CraftingManager.func_192413_b(p2, p0);
        if (r != null) p3.func_193056_a(r);
        p3.func_70299_a(0, r == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : r.func_77572_b(p2));
    }
    /** enchantItem (window buttons): nothing by default */
    public boolean func_75140_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, int p1) { return false; }
    /** clearContainer: what lies in the window's own slots (a crafting grid) goes back to the player, or on the ground when they died */
    protected void func_193327_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.world.World p1, legacybridge.v1122.net.minecraft.inventory.IInventory p2) {
        for (int i = 0; i < p2.func_70302_i_(); i++) {
            var s = p2.func_70304_b(i);
            if (p0.func_70089_S()) p0.field_71071_by.func_191975_a(p1, s); else p0.func_71019_a(s, false);
        }
    }
    /** canDragIntoSlot */
    public boolean func_94531_b(legacybridge.v1122.net.minecraft.inventory.Slot p0) { return true; }
    /** calcRedstoneFromInventory: a comparator's 0-15 by how full it is */
    public static int func_94526_b(legacybridge.v1122.net.minecraft.inventory.IInventory p0) {
        if (p0 == null) return 0;
        int filled = 0;
        float sum = 0F;
        for (int i = 0; i < p0.func_70302_i_(); i++) {
            var s = p0.func_70301_a(i);
            if (s.func_190926_b()) continue;
            sum += (float) s.func_190916_E() / Math.min(p0.func_70297_j_(), s.func_77976_d());
            filled++;
        }
        return (int) Math.floor(sum / p0.func_70302_i_() * 14F) + (filled > 0 ? 1 : 0);
    }
    /** removeListener */
    public void func_82847_b(legacybridge.v1122.net.minecraft.inventory.IContainerListener p0) { field_75149_d.remove(p0); }
    // ---- added by tools/stubgen --merge
    // getCanCraft / setCanCraft: mods ignore a window's messages unless this says yes
    private final java.util.Set<Object> cannotCraft = new java.util.HashSet<>();
    public boolean func_75129_b(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) { return !cannotCraft.contains(p); }
    public void func_75128_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p, boolean can) { if (can) cannotCraft.remove(p); else cannotCraft.add(p); }
}
