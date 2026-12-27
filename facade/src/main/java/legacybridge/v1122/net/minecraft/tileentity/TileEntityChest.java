// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.tileentity;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class TileEntityChest extends legacybridge.v1122.net.minecraft.tileentity.TileEntityLockableLoot implements legacybridge.v1122.net.minecraft.util.ITickable {
    public legacybridge.v1122.net.minecraft.block.BlockChest.Type func_145980_j() {
        legacybridge.facade.Stub.hit("TileEntityChest.func_145980_j()Lnet/minecraft/block/BlockChest$Type;");
        return null;
    }
    // 1.12.2's chest inventory, lid and open count (Thaumcraft's hungry chest extends this)
    private legacybridge.v1122.net.minecraft.util.NonNullList field_145985_p = legacybridge.v1122.net.minecraft.util.NonNullList.func_191197_a(27, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a); // chestContents
    protected TileEntityChest() {}
    /** getSizeInventory */
    @Override public int func_70302_i_() { return 27; }
    /** isEmpty */
    @Override public boolean func_191420_l() { func_184281_d(null); for (Object o : field_145985_p) if (!((legacybridge.v1122.net.minecraft.item.ItemStack) o).func_190926_b()) return false; return true; }
    /** getStackInSlot */
    @Override public legacybridge.v1122.net.minecraft.item.ItemStack func_70301_a(int i) { func_184281_d(null); return (legacybridge.v1122.net.minecraft.item.ItemStack) field_145985_p.get(i); }
    /** decrStackSize */
    @Override public legacybridge.v1122.net.minecraft.item.ItemStack func_70298_a(int i, int n) {
        func_184281_d(null);
        var r = legacybridge.v1122.net.minecraft.inventory.ItemStackHelper.func_188382_a(field_145985_p, i, n);
        if (!r.func_190926_b()) func_70296_d();
        return r;
    }
    /** removeStackFromSlot */
    @Override public legacybridge.v1122.net.minecraft.item.ItemStack func_70304_b(int i) { func_184281_d(null); return legacybridge.v1122.net.minecraft.inventory.ItemStackHelper.func_188383_a(field_145985_p, i); }
    /** setInventorySlotContents */
    @Override public void func_70299_a(int i, legacybridge.v1122.net.minecraft.item.ItemStack s) {
        func_184281_d(null);
        field_145985_p.set(i, s);
        if (s.func_190916_E() > func_70297_j_()) s.func_190920_e(func_70297_j_());
        func_70296_d();
    }
    /** getInventoryStackLimit */
    @Override public int func_70297_j_() { return 64; }
    /** isUsableByPlayer */
    @Override public boolean func_70300_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) { return true; } // shortcut: no distance check
    /** isItemValidForSlot */
    @Override public boolean func_94041_b(int i, legacybridge.v1122.net.minecraft.item.ItemStack s) { return true; }
    /** clear */
    @Override public void func_174888_l() { field_145985_p.clear(); }
    @Override public int func_174887_a_(int id) { return 0; }
    @Override public void func_174885_b(int id, int v) {}
    @Override public int func_174890_g() { return 0; }
    /** getName */
    @Override public java.lang.String func_70005_c_() { return "container.chest"; }
    /** hasCustomName */
    @Override public boolean func_145818_k_() { return false; }
    /** openInventory: counts the players, so the lid opens (a block event the client's tile hears) */
    @Override public void func_174889_b(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) {
        if (p.func_175149_v()) return;
        if (field_145987_o < 0) field_145987_o = 0;
        field_145987_o++;
        field_145850_b.func_175641_c(field_174879_c, func_145838_q(), 1, field_145987_o);
    }
    /** closeInventory */
    @Override public void func_174886_c(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) {
        if (p.func_175149_v()) return;
        field_145987_o--;
        field_145850_b.func_175641_c(field_174879_c, func_145838_q(), 1, field_145987_o);
    }
    /** receiveClientEvent 1: the number of players with it open */
    @Override public boolean func_145842_c(int id, int n) { if (id == 1) { field_145987_o = n; return true; } return super.func_145842_c(id, n); }
    /** update: the lid swings (shortcut: no sounds, no recount of the players) */
    @Override public void func_73660_a() {
        field_145986_n = field_145989_m;
        if (field_145987_o > 0 && field_145989_m < 1F) field_145989_m = Math.min(1F, field_145989_m + 0.1F);
        else if (field_145987_o <= 0 && field_145989_m > 0F) field_145989_m = Math.max(0F, field_145989_m - 0.1F);
    }
    @Override public void func_145839_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {
        super.func_145839_a(tag);
        field_145985_p = legacybridge.v1122.net.minecraft.util.NonNullList.func_191197_a(27, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a);
        if (!func_184283_b(tag)) legacybridge.v1122.net.minecraft.inventory.ItemStackHelper.func_191283_b(tag, field_145985_p);
    }
    @Override public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_189515_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {
        super.func_189515_b(tag);
        if (!func_184282_c(tag)) legacybridge.v1122.net.minecraft.inventory.ItemStackHelper.func_191282_a(tag, field_145985_p);
        return tag;
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.tileentity.TileEntityChest field_145992_i;
    public legacybridge.v1122.net.minecraft.tileentity.TileEntityChest field_145990_j;
    public legacybridge.v1122.net.minecraft.tileentity.TileEntityChest field_145991_k;
    public legacybridge.v1122.net.minecraft.tileentity.TileEntityChest field_145988_l;
    /** checkForAdjacentChests: shortcut: no double chests */
    public void func_145979_i() { field_145984_a = true; }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraftforge.items.VanillaDoubleChestItemHandler doubleChestHandler;
    // ---- added by tools/stubgen --merge
    public boolean field_145984_a;
    public float field_145989_m;
    public float field_145986_n;
    public int field_145987_o;
    // ---- added by tools/stubgen --merge
    public void func_145836_u() {
        legacybridge.facade.Stub.hit("TileEntityChest.func_145836_u()V");
    }
}
