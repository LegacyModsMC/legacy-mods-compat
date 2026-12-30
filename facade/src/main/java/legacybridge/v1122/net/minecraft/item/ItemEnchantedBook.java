// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemEnchantedBook extends legacybridge.v1122.net.minecraft.item.Item {
    /** getEnchantments: its "StoredEnchantments" list */
    public static legacybridge.v1122.net.minecraft.nbt.NBTTagList func_92110_g(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return p0.func_77942_o() ? p0.func_77978_p().func_150295_c("StoredEnchantments", 10) : new legacybridge.v1122.net.minecraft.nbt.NBTTagList(); }
    public ItemEnchantedBook() {}
    /** getEnchantedItemStack: a book holding that enchantment */
    public static legacybridge.v1122.net.minecraft.item.ItemStack func_92111_a(legacybridge.v1122.net.minecraft.enchantment.EnchantmentData p0) {
        var book = new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151134_bR);
        var tag = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        tag.func_74777_a("id", (short) legacybridge.v1122.net.minecraft.enchantment.Enchantment.func_185258_b(p0.field_76302_b));
        tag.func_74777_a("lvl", (short) p0.field_76303_c);
        var list = new legacybridge.v1122.net.minecraft.nbt.NBTTagList();
        list.func_74742_a(tag);
        book.func_77983_a("StoredEnchantments", list);
        return book;
    }
    // ---- added by tools/stubgen --merge
    /** addEnchantment: the higher level stays */
    public static void func_92115_a(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.enchantment.EnchantmentData p1) { var list = func_92110_g(p0); short id = (short) legacybridge.v1122.net.minecraft.enchantment.Enchantment.func_185258_b(p1.field_76302_b);
        for (int i = 0; i < list.func_74745_c(); i++) { var e = list.func_150305_b(i); if (e.func_74765_d("id") == id) { if (e.func_74765_d("lvl") < p1.field_76303_c) e.func_74777_a("lvl", (short) p1.field_76303_c); return; } }
        var e = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound(); e.func_74777_a("id", id); e.func_74777_a("lvl", (short) p1.field_76303_c); list.func_74742_a(e);
        if (!p0.func_77942_o()) p0.func_77982_d(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound());
        p0.func_77978_p().func_74782_a("StoredEnchantments", list); }
}
