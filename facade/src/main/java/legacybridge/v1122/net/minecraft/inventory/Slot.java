// Started as a GENERATED STUB by tools/stubgen; implemented as 1.12.2's Slot.
package legacybridge.v1122.net.minecraft.inventory;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Slot {
    private int field_75225_a;                 // slotIndex
    public legacybridge.v1122.net.minecraft.inventory.IInventory field_75224_c; // inventory
    public int field_75222_d;                  // slotNumber
    public int field_75223_e;                  // xPos
    public int field_75221_f;                  // yPos

    public Slot(legacybridge.v1122.net.minecraft.inventory.IInventory inventory, int index, int x, int y) {
        this.field_75224_c = inventory;
        this.field_75225_a = index;
        this.field_75223_e = x;
        this.field_75221_f = y;
    }
    protected Slot() {}

    /** onSlotChange */
    public void func_75220_a(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.item.ItemStack p1) {}
    /** onTake */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_190901_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.item.ItemStack stack) { func_75218_e(); return stack; }
    /** isItemValid */
    public boolean func_75214_a(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return true; }
    /** getStack */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_75211_c() { return field_75224_c.func_70301_a(field_75225_a); }
    /** getHasStack */
    public boolean func_75216_d() { return !func_75211_c().func_190926_b(); }
    /** putStack */
    public void func_75215_d(legacybridge.v1122.net.minecraft.item.ItemStack stack) { field_75224_c.func_70299_a(field_75225_a, stack); func_75218_e(); }
    /** onSlotChanged */
    public void func_75218_e() { field_75224_c.func_70296_d(); }
    /** getSlotStackLimit */
    public int func_75219_a() { return field_75224_c.func_70297_j_(); }
    /** getItemStackLimit */
    public int func_178170_b(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return func_75219_a(); }
    /** getSlotTexture */
    public java.lang.String func_178171_c() { return null; }
    /** decrStackSize */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_75209_a(int amount) { return field_75224_c.func_70298_a(field_75225_a, amount); }
    /** isHere */
    public boolean func_75217_a(legacybridge.v1122.net.minecraft.inventory.IInventory inv, int index) { return inv == field_75224_c && index == field_75225_a; }
    /** canTakeStack */
    public boolean func_82869_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { return true; }
    public legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite getBackgroundSprite() { return null; }
    public int getSlotIndex() { return field_75225_a; }
    /** isEnabled */
    public boolean func_111238_b() { return true; }
    public legacybridge.v1122.net.minecraft.util.ResourceLocation getBackgroundLocation() {
        legacybridge.facade.Stub.hit("Slot.getBackgroundLocation()Lnet/minecraft/util/ResourceLocation;");
        return null;
    }
    public void setBackgroundLocation(legacybridge.v1122.net.minecraft.util.ResourceLocation p0) {
        legacybridge.facade.Stub.hit("Slot.setBackgroundLocation(Lnet/minecraft/util/ResourceLocation;)V");
    }
    public void setBackgroundName(java.lang.String p0) {
        legacybridge.facade.Stub.hit("Slot.setBackgroundName(Ljava/lang/String;)V");
    }
    // ---- added by tools/stubgen --merge
    protected void func_75210_a(legacybridge.v1122.net.minecraft.item.ItemStack p0, int p1) {
        // nothing by default, as 1.12.2
    }
    protected void func_75208_c(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        // nothing by default, as 1.12.2
    }
    // ---- added by tools/stubgen --merge
    protected void func_190900_b(int p0) {
        // nothing by default, as 1.12.2
    }
}
