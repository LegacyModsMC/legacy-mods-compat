// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.potion;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PotionUtils {
    /** appendEffects. shortcut: the effects are not stored on the stack (potions aren't drinkable yet); the stack comes back as is. */
    public static legacybridge.v1122.net.minecraft.item.ItemStack func_185184_a(legacybridge.v1122.net.minecraft.item.ItemStack p0, java.util.Collection p1) { return p0; }
    protected PotionUtils() {}
    /** getEffectsFromStack. shortcut: none, potion contents aren't modelled */
    public static java.util.List func_185189_a(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return new java.util.ArrayList(); }
    /** getPotionColor: that of a potion without effects */
    public static int func_185183_a(legacybridge.v1122.net.minecraft.potion.PotionType p0) { return 3694022; }
    /** getPotionFromItem: by the stack's "Potion" tag, else the empty type */
    public static legacybridge.v1122.net.minecraft.potion.PotionType func_185191_c(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        var tag = p0.func_77978_p();
        return legacybridge.v1122.net.minecraft.init.PotionTypes.legacyBridgeByName(tag == null ? "" : tag.func_74779_i("Potion"));
    }
    /** addPotionToItemStack */
    public static legacybridge.v1122.net.minecraft.item.ItemStack func_185188_a(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.potion.PotionType p1) {
        if (p1 == legacybridge.v1122.net.minecraft.init.PotionTypes.field_185229_a) { if (p0.func_77942_o()) p0.func_77978_p().func_82580_o("Potion"); }
        else if (p1 != null && p1.getRegistryName() != null) p0.func_77983_a("Potion", new legacybridge.v1122.net.minecraft.nbt.NBTTagString(p1.getRegistryName().toString()));
        return p0;
    }
}
