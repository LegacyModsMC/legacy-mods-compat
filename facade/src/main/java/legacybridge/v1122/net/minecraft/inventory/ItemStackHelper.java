// Started as a GENERATED STUB (tools/stubgen); implemented to 1.12.2 semantics.
package legacybridge.v1122.net.minecraft.inventory;

import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.nbt.NBTTagList;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemStackHelper {
    /** getAndSplit */
    public static ItemStack func_188382_a(java.util.List list, int index, int amount) {
        return index >= 0 && index < list.size() && !((ItemStack) list.get(index)).func_190926_b() && amount > 0 ? ((ItemStack) list.get(index)).func_77979_a(amount) : ItemStack.field_190927_a;
    }
    /** getAndRemove */
    public static ItemStack func_188383_a(java.util.List list, int index) {
        return index >= 0 && index < list.size() ? (ItemStack) list.set(index, ItemStack.field_190927_a) : ItemStack.field_190927_a;
    }
    /** saveAllItems: an "Items" list of the non-empty stacks with their "Slot". */
    public static NBTTagCompound func_191282_a(NBTTagCompound tag, legacybridge.v1122.net.minecraft.util.NonNullList list) {
        NBTTagList items = new NBTTagList();
        for (int i = 0; i < list.size(); i++) {
            ItemStack s = (ItemStack) list.get(i);
            if (s.func_190926_b()) continue;
            NBTTagCompound c = new NBTTagCompound();
            c.func_74774_a("Slot", (byte) i);
            s.func_77955_b(c);
            items.func_74742_a(c);
        }
        if (!items.func_82582_d()) tag.func_74782_a("Items", items);
        return tag;
    }
    /** loadAllItems */
    public static void func_191283_b(NBTTagCompound tag, legacybridge.v1122.net.minecraft.util.NonNullList list) {
        NBTTagList items = tag.func_150295_c("Items", 10);
        for (int i = 0; i < items.func_74745_c(); i++) {
            NBTTagCompound c = items.func_150305_b(i);
            int slot = c.func_74771_c("Slot") & 255;
            if (slot < list.size()) list.set(slot, new ItemStack(c));
        }
    }
    protected ItemStackHelper() {}
}
