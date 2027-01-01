// 1.12.2's bed tile entity: the colour of the item it was placed from (mods' beds draw and drop by it).
package legacybridge.v1122.net.minecraft.tileentity;

import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;

public class TileEntityBed extends TileEntity {
    private int color;
    public TileEntityBed() {}
    public void func_193051_a(ItemStack stack) { color = stack.func_77960_j(); }
    public boolean func_193050_e() { return (func_145832_p() & 8) > 0; }
    public ItemStack func_193049_f() { return new ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151104_aV, 1, color); }
    @Override public void func_145839_a(NBTTagCompound tag) { super.func_145839_a(tag); if (tag.func_74764_b("color")) color = tag.func_74762_e("color"); }
    @Override public NBTTagCompound func_189515_b(NBTTagCompound tag) { super.func_189515_b(tag); tag.func_74768_a("color", color); return tag; }
}
