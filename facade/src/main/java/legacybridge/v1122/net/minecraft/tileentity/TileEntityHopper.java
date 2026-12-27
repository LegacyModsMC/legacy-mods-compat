// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 (Tinkers' wooden hopper is one).
package legacybridge.v1122.net.minecraft.tileentity;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class TileEntityHopper extends legacybridge.v1122.net.minecraft.tileentity.TileEntityLockableLoot implements legacybridge.v1122.net.minecraft.tileentity.IHopper, legacybridge.v1122.net.minecraft.util.ITickable {
    public legacybridge.v1122.net.minecraft.util.NonNullList field_145900_a = legacybridge.v1122.net.minecraft.util.NonNullList.func_191197_a(5, NONE); // inventory
    private static final legacybridge.v1122.net.minecraft.item.ItemStack NONE = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
    public int field_145901_j = -1; // transferCooldown (public: Tinkers' access transformer)
    public TileEntityHopper() {}
    /** setTransferCooldown (Tinkers' wooden one doubles it) */
    public void func_145896_c(int ticks) { field_145901_j = ticks; }
    /** mayTransfer */
    public boolean func_174914_o() { return field_145901_j > 8; }
    @Override public int func_70302_i_() { return field_145900_a.size(); }
    @Override public boolean func_191420_l() { for (Object o : field_145900_a) if (!((legacybridge.v1122.net.minecraft.item.ItemStack) o).func_190926_b()) return false; return true; }
    @Override public legacybridge.v1122.net.minecraft.item.ItemStack func_70301_a(int i) { func_184281_d(null); return (legacybridge.v1122.net.minecraft.item.ItemStack) field_145900_a.get(i); }
    @Override public legacybridge.v1122.net.minecraft.item.ItemStack func_70298_a(int i, int n) { func_184281_d(null); return legacybridge.v1122.net.minecraft.inventory.ItemStackHelper.func_188382_a(field_145900_a, i, n); }
    @Override public legacybridge.v1122.net.minecraft.item.ItemStack func_70304_b(int i) { func_184281_d(null); return legacybridge.v1122.net.minecraft.inventory.ItemStackHelper.func_188383_a(field_145900_a, i); }
    @Override public void func_70299_a(int i, legacybridge.v1122.net.minecraft.item.ItemStack s) {
        func_184281_d(null);
        field_145900_a.set(i, s);
        if (s.func_190916_E() > func_70297_j_()) s.func_190920_e(func_70297_j_());
    }
    @Override public int func_70297_j_() { return 64; }
    /** isUsableByPlayer */
    @Override public boolean func_70300_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) {
        return field_145850_b.func_175625_s(field_174879_c) == this && p.func_70092_e(field_174879_c.func_177958_n() + 0.5D, field_174879_c.func_177956_o() + 0.5D, field_174879_c.func_177952_p() + 0.5D) <= 64.0D;
    }
    @Override public void func_174889_b(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) {}
    @Override public void func_174886_c(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) {}
    @Override public boolean func_94041_b(int i, legacybridge.v1122.net.minecraft.item.ItemStack s) { return true; }
    @Override public int func_174887_a_(int id) { return 0; }
    @Override public void func_174885_b(int id, int v) {}
    @Override public int func_174890_g() { return 0; }
    @Override public void func_174888_l() { func_184281_d(null); field_145900_a.clear(); }
    @Override public java.lang.String func_70005_c_() { return func_145818_k_() ? field_190577_o : "container.hopper"; }
    @Override public boolean func_145818_k_() { return field_190577_o != null && !field_190577_o.isEmpty(); }
    @Override public void func_145839_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {
        super.func_145839_a(tag);
        field_145900_a = legacybridge.v1122.net.minecraft.util.NonNullList.func_191197_a(func_70302_i_(), NONE);
        if (!func_184283_b(tag)) legacybridge.v1122.net.minecraft.inventory.ItemStackHelper.func_191283_b(tag, field_145900_a);
        if (tag.func_150297_b("CustomName", 8)) field_190577_o = tag.func_74779_i("CustomName");
        field_145901_j = tag.func_74762_e("TransferCooldown");
    }
    @Override public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_189515_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {
        super.func_189515_b(tag);
        if (!func_184282_c(tag)) legacybridge.v1122.net.minecraft.inventory.ItemStackHelper.func_191282_a(tag, field_145900_a);
        tag.func_74768_a("TransferCooldown", field_145901_j);
        if (func_145818_k_()) tag.func_74778_a("CustomName", field_190577_o);
        return tag;
    }

    /** update: once the last move has cooled down, one item on and one item in */
    @Override public void func_73660_a() {
        if (field_145850_b == null || field_145850_b.field_72995_K || --field_145901_j > 0) return;
        func_145896_c(0);
        func_145887_i();
    }
    /** updateHopper */
    protected boolean func_145887_i() {
        int meta = func_145832_p();
        if ((meta & 8) != 0) return false; // switched off by redstone
        boolean moved = !func_191420_l() && pushOut(legacybridge.v1122.net.minecraft.util.EnumFacing.func_82600_a(meta & 7));
        boolean full = true;
        for (Object o : field_145900_a) if (((legacybridge.v1122.net.minecraft.item.ItemStack) o).func_190916_E() < Math.max(1, ((legacybridge.v1122.net.minecraft.item.ItemStack) o).func_77976_d())) { full = false; break; }
        if (!full) moved |= pullIn();
        if (!moved) return false;
        func_145896_c(8);
        func_70296_d();
        return true;
    }
    /** The inventory next door as Forge's item handler. shortcut: blocks only, no chest or hopper minecarts */
    private legacybridge.v1122.net.minecraftforge.items.IItemHandler next(legacybridge.v1122.net.minecraft.util.EnumFacing to) {
        var te = field_145850_b.func_175625_s(field_174879_c.func_177972_a(to));
        var side = to.func_176734_d();
        var cap = legacybridge.v1122.net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY;
        if (te == null) return null;
        if (te.hasCapability(cap, side)) return (legacybridge.v1122.net.minecraftforge.items.IItemHandler) te.getCapability(cap, side);
        return te instanceof legacybridge.v1122.net.minecraft.inventory.ISidedInventory s ? new legacybridge.v1122.net.minecraftforge.items.wrapper.SidedInvWrapper(s, side)
                : te instanceof legacybridge.v1122.net.minecraft.inventory.IInventory i ? new legacybridge.v1122.net.minecraftforge.items.wrapper.InvWrapper(i) : null;
    }
    private boolean pushOut(legacybridge.v1122.net.minecraft.util.EnumFacing to) {
        var into = next(to);
        if (into == null) return false;
        for (int i = 0; i < func_70302_i_(); i++) {
            if (func_70301_a(i).func_190926_b()) continue;
            var one = func_70301_a(i).func_77946_l();
            one.func_190920_e(1);
            for (int j = 0; j < into.getSlots(); j++) if (into.insertItem(j, one, false).func_190926_b()) { func_70298_a(i, 1); return true; }
        }
        return false;
    }
    private boolean pullIn() {
        var from = next(legacybridge.v1122.net.minecraft.util.EnumFacing.UP);
        if (from != null) {
            for (int i = 0; i < from.getSlots(); i++) {
                var one = from.extractItem(i, 1, true);
                for (int j = 0; j < func_70302_i_() && !one.func_190926_b(); j++) {
                    var here = func_70301_a(j);
                    if (!func_94041_b(j, one) || !here.func_190926_b() && (here.func_190916_E() >= Math.min(here.func_77976_d(), func_70297_j_())
                            || !legacybridge.v1122.net.minecraftforge.items.ItemHandlerHelper.canItemStacksStack(one, here))) continue;
                    one = from.extractItem(i, 1, false);
                    if (one.func_190926_b()) break;
                    if (here.func_190926_b()) func_70299_a(j, one); else here.func_190917_f(1);
                    return true;
                }
            }
            return false;
        }
        double x = field_174879_c.func_177958_n(), y = field_174879_c.func_177956_o() + 0.5D, z = field_174879_c.func_177952_p();
        for (Object o : field_145850_b.func_175647_a(legacybridge.v1122.net.minecraft.entity.item.EntityItem.class, new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(x, y, z, x + 1, y + 1.5D, z + 1),
                legacybridge.v1122.net.minecraft.util.EntitySelectors.field_94557_a)) {
            var item = (legacybridge.v1122.net.minecraft.entity.item.EntityItem) o;
            var was = item.func_92059_d();
            if (was.func_190926_b()) continue;
            var left = func_174918_a(null, this, was.func_77946_l(), null);
            if (left.func_190926_b()) { item.func_70106_y(); return true; }
            if (left.func_190916_E() < was.func_190916_E()) item.func_92058_a(left);
        }
        return false;
    }
    /** An empty hopper that is handed something waits before passing it on. */
    @Override protected legacybridge.v1122.net.minecraftforge.items.IItemHandler createUnSidedHandler() {
        return new legacybridge.v1122.net.minecraftforge.items.wrapper.InvWrapper(this) {
            @Override public legacybridge.v1122.net.minecraft.item.ItemStack insertItem(int slot, legacybridge.v1122.net.minecraft.item.ItemStack stack, boolean simulate) {
                boolean wasEmpty = !simulate && func_191420_l();
                int had = stack.func_190916_E();
                var left = super.insertItem(slot, stack, simulate);
                if (wasEmpty && left.func_190916_E() < had && !func_174914_o()) func_145896_c(8);
                return left;
            }
        };
    }
    // ---- added by tools/stubgen --merge
    /** putStackInInventoryAllSlots: 1.12.2's hopper insert, used by mods that move items between inventories (Roost's collector). */
    public static legacybridge.v1122.net.minecraft.item.ItemStack func_174918_a(legacybridge.v1122.net.minecraft.inventory.IInventory source, legacybridge.v1122.net.minecraft.inventory.IInventory dest, legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.util.EnumFacing side) {
        if (dest instanceof legacybridge.v1122.net.minecraft.inventory.ISidedInventory sided && side != null) {
            int[] slots = sided.func_180463_a(side);
            for (int k = 0; k < slots.length && !stack.func_190926_b(); k++) stack = insert(dest, stack, slots[k], side);
        } else {
            int n = dest.func_70302_i_();
            for (int k = 0; k < n && !stack.func_190926_b(); k++) stack = insert(dest, stack, k, side);
        }
        return stack;
    }

    private static legacybridge.v1122.net.minecraft.item.ItemStack insert(legacybridge.v1122.net.minecraft.inventory.IInventory dest, legacybridge.v1122.net.minecraft.item.ItemStack stack, int slot, legacybridge.v1122.net.minecraft.util.EnumFacing side) {
        var in = dest.func_70301_a(slot);
        boolean ok = dest.func_94041_b(slot, stack) && (!(dest instanceof legacybridge.v1122.net.minecraft.inventory.ISidedInventory sd) || sd.func_180462_a(slot, stack, side));
        if (!ok) return stack;
        boolean changed = false;
        if (in.func_190926_b()) { dest.func_70299_a(slot, stack); stack = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a; changed = true; }
        else if (in.func_77973_b() == stack.func_77973_b() && in.func_77960_j() == stack.func_77960_j() && in.func_190916_E() < in.func_77976_d()
                && legacybridge.v1122.net.minecraft.item.ItemStack.func_77970_a(in, stack)) {
            int j = Math.min(stack.func_190916_E(), stack.func_77976_d() - in.func_190916_E());
            stack.func_190918_g(j); in.func_190917_f(j); changed = j > 0;
        }
        if (changed) dest.func_70296_d();
        return stack;
    }
}
